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

package io.spine.tools.compiler.render

import com.google.protobuf.Empty
import io.spine.annotation.Internal

/**
 * A factory of [TextCoordinates] instances.
 *
 * This interface serves as a trait for the [InsertionPoint] type.
 * The methods it provides are meant to be used by the authors of custom insertion points.
 */
@Internal
public sealed interface CoordinatesFactory {

    /**
     * Obtains coordinates pointing at a specific line and column in the file.
     */
    public fun at(line: Int, column: Int): TextCoordinates {
        val cursor = cursor {
            this.line = line
            this.column = column
        }
        return textCoordinates {
            inline = cursor
        }
    }

    /**
     * Obtains coordinates pointing at the beginning of a specific line in the text.
     */
    public fun atLine(line: Int): TextCoordinates = textCoordinates {
        wholeLine = line
    }

    public companion object {

        /**
         * Obtains coordinates pointing at the beginning of the first line in the text.
         */
        @get:JvmName("startOfFile")
        @get:JvmStatic
        public val startOfFile: TextCoordinates = textCoordinates {
            wholeLine = 0
        }

        /**
         * Obtains coordinates pointing at the point after the last line in the text.
         */
        @get:JvmName("endOfFile")
        @get:JvmStatic
        public val endOfFile: TextCoordinates = textCoordinates {
            endOfText = Empty.getDefaultInstance()
        }

        /**
         * Obtains coordinates that do not point at anywhere in the text.
         *
         * The insertion point will NOT be placed in the file at question.
         */
        @get:JvmName("nowhere")
        @get:JvmStatic
        public val nowhere: TextCoordinates = textCoordinates {
            nowhere = Empty.getDefaultInstance()
        }
    }
}
