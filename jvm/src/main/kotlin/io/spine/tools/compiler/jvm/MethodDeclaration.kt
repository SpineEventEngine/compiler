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

/**
 * A declaration of a Java method.
 *
 * An example usage:
 *
 * ```
 * val validate = MethodDeclaration(
 *     """
 *     public java.util.Optional<io.spine.validation.ValidationError> validate() {
 *         var noParent = io.spine.base.FieldPath.getDefaultInstance();
 *         return validate(noParent);
 *     }
 *     """
 * )
 * ```
 */
public class MethodDeclaration(code: String) : MemberDeclaration(code)
