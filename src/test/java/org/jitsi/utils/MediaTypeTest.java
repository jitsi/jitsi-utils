/*
 * Copyright @ 2018 - present 8x8, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jitsi.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.*;

public class MediaTypeTest
{
    @Test
    public void parsesLowerCaseNames()
    {
        assertEquals(MediaType.AUDIO, MediaType.parseString("audio"));
        assertEquals(MediaType.VIDEO, MediaType.parseString("video"));
        assertEquals(MediaType.TEXT, MediaType.parseString("text"));
        assertEquals(MediaType.APPLICATION, MediaType.parseString("application"));
        assertEquals(MediaType.MESSAGE, MediaType.parseString("message"));
        assertEquals(MediaType.IMAGE, MediaType.parseString("image"));
        assertEquals(MediaType.CONTROL, MediaType.parseString("control"));
        assertEquals(MediaType.DATA, MediaType.parseString("data"));
    }

    @Test
    public void parsesTheNameOfEachConstantInAnyCase()
    {
        for (MediaType mediaType : MediaType.values())
        {
            String name = mediaType.toString();
            assertEquals(mediaType, MediaType.parseString(name));
            assertEquals(mediaType, MediaType.parseString(name.toUpperCase(Locale.ROOT)));
            assertEquals(mediaType, MediaType.parseString(mixedCase(name)));
        }
    }

    @Test
    public void parsesMixedCaseNames()
    {
        assertEquals(MediaType.AUDIO, MediaType.parseString("Audio"));
        assertEquals(MediaType.VIDEO, MediaType.parseString("viDEO"));
        assertEquals(MediaType.APPLICATION, MediaType.parseString("ApPlIcAtIoN"));
        assertEquals(MediaType.MESSAGE, MediaType.parseString("MESSAGE"));
        assertEquals(MediaType.IMAGE, MediaType.parseString("IMAGE"));
    }

    @Test
    public void resultDoesNotDependOnTheDefaultLocale()
    {
        Locale saved = Locale.getDefault();
        try
        {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals(MediaType.IMAGE, MediaType.parseString("IMAGE"));
            assertEquals(MediaType.IMAGE, MediaType.parseString("image"));
            assertEquals(MediaType.VIDEO, MediaType.parseString("VIDEO"));
            assertEquals(MediaType.APPLICATION, MediaType.parseString("APPLICATION"));
            assertThrows(IllegalArgumentException.class, () -> MediaType.parseString("İmage"));
            assertThrows(IllegalArgumentException.class, () -> MediaType.parseString("vıdeo"));
        }
        finally
        {
            Locale.setDefault(saved);
        }
    }

    @Test
    public void doesNotParseNamesWithLettersThatAreNotAscii()
    {
        // U+0131 (dotless i) has the upper case form "I".
        assertNotParsed("audıo");
        assertNotParsed("AUDıO");
        assertNotParsed("vıdeo");
        assertNotParsed("applıcatıon");
        assertNotParsed("ımage");
        // U+0130 (I with dot above) has the lower case form "i".
        assertNotParsed("audİo");
        assertNotParsed("İMAGE");
        // U+017F (long s) has the upper case form "S".
        assertNotParsed("meſſage");
        assertNotParsed("meſsage");
        assertNotParsed("MESſAGE");
        // Characters that look like ASCII letters, but have no case mapping to them.
        assertNotParsed("аudio");
        assertNotParsed("ａｕｄｉｏ");
        assertNotParsed("dáta");
        assertNotParsed("te×t");
    }

    @Test
    public void doesNotParseOtherValues()
    {
        assertNotParsed(null);
        assertNotParsed("");
        assertNotParsed("audi");
        assertNotParsed("audio ");
        assertNotParsed(" audio");
        assertNotParsed("audios");
        assertNotParsed("audio\u0000");
        assertNotParsed("screen");
        // The characters next to the ASCII letters in the code table.
        assertNotParsed("d@ta");
        assertNotParsed("d`ta");
        assertNotParsed("te[t");
        assertNotParsed("te{t");
    }

    private static void assertNotParsed(String value)
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> MediaType.parseString(value),
            () -> "value: " + escape(value));
    }

    /** Converts every second ASCII letter to upper case. */
    private static String mixedCase(String s)
    {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++)
        {
            char c = s.charAt(i);
            sb.append(i % 2 == 0 && c >= 'a' && c <= 'z' ? (char) (c - ('a' - 'A')) : c);
        }
        return sb.toString();
    }

    private static String escape(String s)
    {
        if (s == null)
        {
            return "null";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray())
        {
            sb.append(c >= 0x20 && c < 0x7f ? String.valueOf(c) : String.format("\\u%04x", (int) c));
        }
        return sb.toString();
    }
}
