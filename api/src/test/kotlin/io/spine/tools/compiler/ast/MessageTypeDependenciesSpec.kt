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

package io.spine.tools.compiler.ast

import com.google.protobuf.Empty
import com.google.protobuf.EmptyProto
import com.google.protobuf.Timestamp
import com.google.protobuf.TimestampProto
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.spine.tools.compiler.ast.Cardinality.CARDINALITY_LIST
import io.spine.tools.compiler.ast.Cardinality.CARDINALITY_MAP
import io.spine.tools.compiler.ast.Cardinality.CARDINALITY_SINGLE
import io.spine.tools.compiler.protobuf.ProtoFileList
import io.spine.tools.compiler.protobuf.toPbSourceFile
import io.spine.tools.compiler.type.TypeSystem
import io.spine.test.type.Article
import io.spine.test.type.Author
import io.spine.test.type.AuthorName
import io.spine.test.type.Issue
import io.spine.test.type.Jungle
import io.spine.test.type.Magazine
import io.spine.test.type.MagazineCover
import io.spine.test.type.MagazineNumber
import io.spine.test.type.MagazineTitle
import io.spine.test.type.MessageTypeDependenciesSpecProto
import io.spine.test.type.OopFun
import io.spine.test.type.Photo
import io.spine.test.type.ProjectId
import io.spine.test.type.ProjectName
import io.spine.test.type.ProjectProto
import io.spine.test.type.ProjectView
import io.spine.test.type.UserId
import io.spine.test.type.UserName
import io.spine.test.type.UserView
import io.spine.test.type.Volume
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`MessageTypeDependencies` should")
internal class MessageTypeDependenciesSpec {

    private val typeSystem: TypeSystem by lazy {
        val descriptors = setOf(
            MessageTypeDependenciesSpecProto.getDescriptor(),
            ProjectProto.getDescriptor(),
            EmptyProto.getDescriptor(),
            TimestampProto.getDescriptor()
        )
        val protoFiles = descriptors.map { java.io.File(it.file.name) }
        val protoSources = descriptors.map { it.toPbSourceFile() }.toSet()
        TypeSystem(ProtoFileList(protoFiles), protoSources)
    }

    private fun allDependenciesOf(type: MessageType): Set<MessageType> =
        MessageTypeDependencies(type, emptySet(), typeSystem).asSet()

    @Test
    fun `collect no types if there are no fields with message type`() {
        val volumeType = messageTypeOf<Volume>()
        val found = allDependenciesOf(volumeType)
        found.shouldBeEmpty()
    }

    @Test
    fun `collect nested types`() {
        val coverType = messageTypeOf<MagazineCover>()
        val found = allDependenciesOf(coverType)
        found.shouldContainExactlyInAnyOrder(
            messageTypeOf<MagazineCover.Headline>(),
            messageTypeOf<Photo>(),
            messageTypeOf<MagazineCover.Url>(),
            messageTypeOf<Article.Headline>(),
        )
    }

    @Test
    fun `obtain the same result in repeated calls`() {
        val coverType = messageTypeOf<MagazineCover>()
        val deps = MessageTypeDependencies(coverType, emptySet(), typeSystem)
        val found = deps.asSet()
        val foundNextTime = deps.asSet()
        found shouldBe foundNextTime
    }

    @Test
    fun `collect types referenced from types of fields`() {
        val projectView = messageTypeOf<ProjectView>()
        val deps = MessageTypeDependencies(projectView, CARDINALITY_SINGLE, typeSystem).asSet()
        deps.shouldContainExactlyInAnyOrder(
            messageTypeOf<ProjectId>(),
            messageTypeOf<ProjectName>(),
            messageTypeOf<UserView>(),
            messageTypeOf<UserId>(),
            messageTypeOf<UserName>(),
        )
    }

    @Test
    fun `collect a single instance of type in case of circular field references`() {
        val authorType = messageTypeOf<Author>()
        val found = allDependenciesOf(authorType)
        found.shouldContainExactlyInAnyOrder(
            authorType,
            messageTypeOf<AuthorName>()
        )
    }

    @Nested inner class
    `allow gathering types by cardinality of fields obtaining` {
        private val funnyType = messageTypeOf<OopFun>()
        private val jungleType = messageTypeOf<Jungle>()
        private val treeType = messageTypeOf<Jungle.BananaTree>()
        private val bananaType = messageTypeOf<Jungle.BananaTree.Banana>()

        private val gorillaType = messageTypeOf<Jungle.Gorilla>()

        @Test
        fun `all fields`() {
            val allTypes = MessageTypeDependencies(funnyType, typeSystem).asSet()

            allTypes.shouldContainExactlyInAnyOrder(
                jungleType,
                treeType,
                bananaType,
                gorillaType
            )
        }

        @Test
        fun `single fields`() {
            val singleTypes =
                MessageTypeDependencies(funnyType, CARDINALITY_SINGLE, typeSystem).asSet()
            singleTypes.shouldContainExactly(jungleType)
        }

        @Test
        fun `map fields`() {
            val mapTypes = MessageTypeDependencies(funnyType, CARDINALITY_MAP, typeSystem).asSet()
            mapTypes.shouldContainExactly(gorillaType)
        }

        @Test
        fun `repeated fields`() {
            val repeatedTypes =
                MessageTypeDependencies(funnyType, CARDINALITY_LIST, typeSystem).asSet()

            repeatedTypes.shouldContainExactlyInAnyOrder(treeType, bananaType)
        }

        @Test
        fun `combination of fields`() {
            val magazine = messageTypeOf<Magazine>()
            val combination =
                MessageTypeDependencies(magazine, setOf(CARDINALITY_SINGLE), typeSystem)
                    .asSet().map { it.qualifiedName }

            val expected = setOf(
                messageTypeOf<Magazine>(),
                messageTypeOf<Empty>(),
                messageTypeOf<Volume>(),
                messageTypeOf<Issue>(),
                messageTypeOf<Timestamp>(),
                messageTypeOf<MagazineTitle>(),
                messageTypeOf<MagazineNumber>(),
            ).map { it.qualifiedName }

            combination.shouldContainExactlyInAnyOrder(expected)
        }
    }
}
