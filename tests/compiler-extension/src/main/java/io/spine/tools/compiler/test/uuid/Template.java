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

package io.spine.tools.compiler.test.uuid;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.collect.ImmutableList.toImmutableList;

/**
 * A {@code String.format()} style code template.
 */
final class Template {

    private static final Splitter NEW_LINE_SPLITTER = Splitter.on(System.lineSeparator());
    private static final Joiner NEW_LINE_JOINER = Joiner.on(System.lineSeparator());

    private final String code;

    private Template(String[] lines) {
        this.code = NEW_LINE_JOINER.join(lines);
    }

    /**
     * Creates a new template from the given code lines.
     *
     * <p>Lines may have {@code String.format()} style insertion points,
     * such as {@code %s}, {@code %d}, etc.
     *
     * <p>If a line contains a new line character, it will be split into two (or more) lines when
     * formatting the template.
     */
    static Template from(String... lines) {
        checkNotNull(lines);
        return new Template(lines);
    }

    /**
     * Inserts the given positional arguments into the template.
     *
     * @return formatted code lines
     */
    ImmutableList<String> format(Object... positionalArgs) {
        var formatted = String.format(code, positionalArgs);
        var lines = NEW_LINE_SPLITTER.splitToStream(formatted)
                                     .collect(toImmutableList());
        return lines;
    }
}
