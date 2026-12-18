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

package io.spine.tools.compiler.test

import com.google.protobuf.StringValue
import io.spine.tools.compiler.ast.find
import io.spine.tools.compiler.context.findSource
import io.spine.tools.compiler.render.Renderer
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.server.query.Querying
import io.spine.server.query.select
import io.spine.tools.code.Java
import kotlin.io.path.Path
import kotlin.io.path.div

/**
 * A renderer that deletes Java classes generated from message types marked as deleted.
 */
public class DeletingRenderer : Renderer<Java>(Java) {

    override fun render(sources: SourceFileSet) {
        val types = (this as Querying).select<DeletedType>().all()
        types.forEach {
            val source = findSource(it.type.file)
            val javaPackage = source!!.header.optionList
                .find("java_package", StringValue::class.java)!!.value
            val simpleName = it.type.name.simpleName
            val javaFileDir = Path(javaPackage.replace('.', '/'))
            val javaFile = javaFileDir/"$simpleName.java"
            sources.file(javaFile)
                   .delete()
        }
    }
}
