/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

package io.spine.tools.compiler.value

import com.google.protobuf.BoolValue
import com.google.protobuf.ByteString
import com.google.protobuf.FieldMask
import com.google.protobuf.fieldMask
import io.kotest.matchers.longs.shouldBeGreaterThan
import io.kotest.matchers.maps.shouldHaveKey
import io.kotest.matchers.shouldBe
import io.spine.base.Time
import io.spine.tools.compiler.given.value.Suit
import io.spine.tools.compiler.given.value.allScalars
import io.spine.tools.compiler.given.value.pip
import io.spine.tools.compiler.test.postcard
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Values` should")
class ValuesSpec {

    @Test
    fun `convert a simple message to a Value`() {
        val v = Time.currentTime().toValue()
        v.messageValue.apply {
            type.simpleName shouldBe "Timestamp"
            fieldsMap shouldHaveKey "seconds"
            fieldsMap["seconds"]!!.intValue shouldBeGreaterThan 0
        }
    }

    @Test
    fun `convert a repeated field`() {
        val v = fieldMask { paths.addAll(listOf("foo", "bar", "baz")) }.toValue()
        v.messageValue.type.qualifiedName shouldBe FieldMask.getDescriptor().fullName
        v.messageValue.fieldsMap shouldHaveKey "paths"
        val list = v.messageValue.fieldsMap["paths"]!!.listValue
        list.valuesList[0].stringValue shouldBe "foo"
        list.valuesList[1].stringValue shouldBe "bar"
        list.valuesList[2].stringValue shouldBe "baz"
    }

    @Test
    fun `convert a map field`() {
        val v = postcard {
            congratulation = "Happy birthday!"
            signatures.put("John", "JD")
            signatures.put("Alan", "Big Al")
        }.toValue()
        v.messageValue.fieldsMap shouldHaveKey "signatures"
        val map = v.messageValue.fieldsMap["signatures"]!!.mapValue
        map.valueList[0].key.stringValue shouldBe "John"
        map.valueList[0].value.stringValue shouldBe "JD"
        map.valueList[1].key.stringValue shouldBe "Alan"
        map.valueList[1].value.stringValue shouldBe "Big Al"
    }

    @Test
    fun `convert a field of every kind`() {
        val bytes = ByteString.copyFromUtf8("xyz")
        val v = allScalars {
            int32Field = 7
            int64Field = 42L
            floatField = 1.5f
            doubleField = 2.5
            boolField = true
            stringField = "hi"
            bytesField = bytes
            suit = Suit.HEARTS
            pip = pip { label = "ace" }
            tags.add("a")
            tags.add("b")
            counts.put("x", 3)
        }.toValue()

        val fields = v.messageValue.fieldsMap
        fields["int32_field"]!!.intValue shouldBe 7L
        fields["int64_field"]!!.intValue shouldBe 42L
        fields["float_field"]!!.doubleValue shouldBe 1.5f.toDouble()
        fields["double_field"]!!.doubleValue shouldBe 2.5
        fields["bool_field"]!!.boolValue shouldBe true
        fields["string_field"]!!.stringValue shouldBe "hi"
        fields["bytes_field"]!!.bytesValue shouldBe bytes
        fields["suit"]!!.enumValue.constNumber shouldBe Suit.HEARTS.number
        fields["pip"]!!.messageValue.fieldsMap["label"]!!.stringValue shouldBe "ace"
        fields["tags"]!!.listValue.valuesList.map { it.stringValue } shouldBe listOf("a", "b")
        fields["counts"]!!.mapValue.valueList
            .single { it.key.stringValue == "x" }.value.intValue shouldBe 3L
    }

    @Test
    fun `expose well-known packed values`() {
        NULL.hasNullValue() shouldBe true
        NULL.nullValue shouldBe NullValue.NULL_VALUE

        packedTrue.unpack(BoolValue::class.java).value shouldBe true
        packedFalse.unpack(BoolValue::class.java).value shouldBe false
    }
}
