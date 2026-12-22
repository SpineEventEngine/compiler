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

package io.spine.tools.compiler.jvm

import com.google.protobuf.ByteString
import com.google.protobuf.ByteString.copyFrom
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.test.TypesTestEnv.enumTypeName
import io.spine.tools.compiler.test.TypesTestEnv.messageTypeName
import io.spine.tools.compiler.test.TypesTestEnv.typeSystem
import io.spine.tools.compiler.value.NULL
import io.spine.tools.compiler.value.Value
import io.spine.tools.compiler.value.enumValue
import io.spine.tools.compiler.value.messageValue
import io.spine.tools.compiler.value.value
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`JavaValueConverter` should convert values into")
internal class JavaValueConverterSpec {

    private val converter = JavaValueConverter(typeSystem)

    @Test
    fun nulls() {
        val value = NULL
        checkCode(value, "null")
    }

    @Test
    fun ints() {
        val value = value { intValue = 42 }
        checkCode(value, "42")
    }

    @Test
    fun floats() {
        val value = value { doubleValue = .1 }
        checkCode(value, "0.1")
    }

    @Test
    fun bool() {
        val value = value { boolValue = true }
        checkCode(value, "true")
    }

    @Test
    fun string() {
        val value = value { stringValue = "hello" }
        checkCode(value, "\"hello\"")
    }

    @Test
    fun bytes() {
        val value = value {
            bytesValue = copyFrom(ByteArray(3) { index -> index.toByte() })
        }
        checkCode(value, "${ByteString::class.qualifiedName}.copyFrom(new byte[]{0, 1, 2})")
    }

    @Test
    fun `empty message`() {
        val emptyMessage = messageValue { type = messageTypeName }
        val value = value { messageValue = emptyMessage }
        checkCode(value, "dev.acme.example.Foo.getDefaultInstance()")
    }

    @Test
    fun `message with a field`() {
        val message = messageValue {
            type = messageTypeName
            fields.put("bar", value { stringValue = "hello there" })
        }
        val value = value { messageValue = message }
        checkCode(value, "dev.acme.example.Foo.newBuilder().setBar(\"hello there\").build()")
    }

    @Test
    fun `enum value`() {
        val enumVal = enumValue {
            type = enumTypeName
            constNumber = 1
        }
        val value = value {
            enumValue = enumVal
        }
        checkCode(value, "dev.acme.example.Kind.forNumber(1)")
    }

    private fun checkCode(value: Value, expectedCode: String) {
        val expression = converter.valueToCode(value)
        expression.toCode() shouldBe expectedCode
    }
}
