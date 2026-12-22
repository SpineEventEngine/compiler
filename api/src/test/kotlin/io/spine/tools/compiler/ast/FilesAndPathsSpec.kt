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

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Extensions for `File`, `Path`, and `java.io.File` should")
internal class FilesAndPathsSpec {

    @Test
    fun `obtain a name of a 'File'`() {
        file { path = "foo/bar/buz.proto" }.name shouldBe "buz.proto"
        file { path = "foo/bar" }.name shouldBe "bar"
        file { path = "fiz.buz" }.name shouldBe "fiz.buz"
    }

    @Test
    fun `obtain a 'File' name without extension`() {
        file { path = "foo/bar.pb.json" }.nameWithoutExtension shouldBe "bar"
        file { path = "foo/bar.proto" }.nameWithoutExtension shouldBe "bar"
        file { path = "foo/bar" }.nameWithoutExtension shouldBe "bar"
    }
}
