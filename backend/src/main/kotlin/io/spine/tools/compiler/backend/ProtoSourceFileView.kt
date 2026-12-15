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

package io.spine.tools.compiler.backend

import io.spine.core.Subscribe
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.ProtobufSourceFile
import io.spine.tools.compiler.ast.event.EnumDiscovered
import io.spine.tools.compiler.ast.event.FileEntered
import io.spine.tools.compiler.ast.event.ServiceDiscovered
import io.spine.tools.compiler.ast.event.TypeDiscovered
import io.spine.tools.compiler.plugin.View

/**
 * A view that collects information about a Protobuf source file.
 */
internal class ProtoSourceFileView
    : View<File, ProtobufSourceFile, ProtobufSourceFile.Builder>() {

    @Subscribe
    fun on(e: FileEntered) = alter {
        file = e.file
        header = e.header
    }

    @Subscribe
    fun on(e: TypeDiscovered) = alter {
        putType(e.type.qualifiedName, e.type)
    }

    @Subscribe
    fun on(e: EnumDiscovered) = alter {
        putEnumType(e.type.qualifiedName, e.type)
    }

    @Subscribe
    fun on(e: ServiceDiscovered) = alter {
        putService(e.service.qualifiedName, e.service)
    }
}
