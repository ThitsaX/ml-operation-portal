/*
 * Copyright (c) 2024-2026 ThitsaWorks Pte. Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.thitsaworks.operation_portal.api.operation.portal.controller.coreServices;

import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

final class AuditJson {

    private AuditJson() { }

    // Quote only integer ID tokens so audit formatting and decimal precision stay intact.
    static String stringifyIds(ObjectMapper objectMapper, String json) {

        if (json == null) {
            return json;
        }

        int first = 0;
        while (first < json.length() && Character.isWhitespace(json.charAt(first))) {
            first++;
        }
        if (first == json.length() || (json.charAt(first) != '{' && json.charAt(first) != '[')) {
            return json;
        }

        StringBuilder result = null;
        int cursor = 0;
        try (var parser = objectMapper.createParser(json)) {
            while (parser.nextToken() != null) {
                if (parser.currentToken() != JsonToken.VALUE_NUMBER_INT) {
                    continue;
                }
                var context = parser.getParsingContext();
                while (context.inArray()) {
                    context = context.getParent();
                }
                String name = context.getCurrentName();
                if (isIdField(name)) {
                    int start = (int) parser.currentTokenLocation().getCharOffset();
                    int end = start + parser.getTextLength();
                    if (result == null) {
                        result = new StringBuilder(json.length());
                    }
                    result
                        .append(json, cursor, start)
                        .append('"')
                        .append(json, start, end)
                        .append('"');
                    cursor = end;
                }
            }
        } catch (IOException ignored) {
            // Some audit entries contain plain text or incomplete JSON.
            return json;
        }
        return result == null ? json : result.append(json, cursor, json.length()).toString();
    }

    private static boolean isIdField(String name) {

        if (name == null) {
            return false;
        }
        // Require a word boundary for lowercase "id" to avoid matching fields like "paid".
        int end = name.length();
        if (name.endsWith("s") || name.endsWith("S")) {
            end--;
        }
        int start = end - 2;
        return start >= 0 && name.regionMatches(true, start, "id", 0, 2) &&
                   (start == 0 || name.charAt(start - 1) == '_' || name.charAt(start) == 'I');
    }

}
