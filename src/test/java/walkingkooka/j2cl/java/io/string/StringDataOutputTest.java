/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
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
 *
 */

package walkingkooka.j2cl.java.io.string;

import org.junit.jupiter.api.Test;
import walkingkooka.ToStringTesting;
import walkingkooka.reflect.PackagePrivateClassTesting;
import walkingkooka.reflect.ThrowableTesting;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertThrows;


public final class StringDataOutputTest implements PackagePrivateClassTesting<StringDataOutput>,
    ThrowableTesting,
    ToStringTesting {

    @Test
    public void testWithNullConsumerFails() {
        assertThrows(
            NullPointerException.class,
            () -> StringDataOutput.with(null)
        );
    }

    @Test
    public void testWriteBoolean() {
        this.writeAndCheck(
            (sdo) -> sdo.writeBoolean(false),
            "0"
        );
    }

    @Test
    public void testWriteBoolean2() {
        this.writeAndCheck(
            (sdo) -> sdo.writeBoolean(true),
            "1"
        );
    }

    @Test
    public void testWriteSeveralBooleans() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeBoolean(true);
                sdo.writeBoolean(false);
                sdo.writeBoolean(true);
            },
            "101"
        );
    }

    @Test
    public void testWriteByte() {
        this.writeAndCheck(
            (sdo) -> sdo.writeByte((byte) 0),
            "0"
        );
    }

    @Test
    public void testWriteByte2() {
        this.writeAndCheck(
            (sdo) -> sdo.writeByte((byte) 255),
            "-1"
        );
    }

    @Test
    public void testWriteByte3() {
        this.writeAndCheck(
            (sdo) -> sdo.writeByte((byte) 1),
            "1"
        );
    }

    @Test
    public void testWriteSeveralBytes() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeByte((byte) 1);
                sdo.writeByte((byte) 2);
                sdo.writeByte((byte) 34);
            },
            "1,2,34"
        );
    }

    @Test
    public void testWriteByteArray() {
        this.writeAndCheck(
            (sdo) -> sdo.write(new byte[]{Byte.MIN_VALUE, -1, 0, Byte.MAX_VALUE}),
            "-128,-1,0,127"
        );
    }

    @Test
    public void testWriteByteArrayRange() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeInt(12);
                sdo.write(new byte[]{1, 2, -3, 4}, 1, 2);
                sdo.writeBoolean(true);
            },
            "12,2,-3,1"
        );
    }

    @Test
    public void testWriteByteArrayEmpty() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.write(new byte[0]);
                sdo.writeChar('A');
                sdo.write(new byte[1], 1, 0);
                sdo.writeByte(2);
            },
            "A2"
        );
    }

    @Test
    public void testWriteByteArrayInvalidRangeFailsBeforeWritingFails() {
        this.writeByteArrayInvalidRangeAndCheck(
            -1,
            1,
            "Invalid offset -1 < 0 or > 2"
        );
    }

    @Test
    public void testWriteByteArrayInvalidRangeFailsBeforeWritingFails2() {
        this.writeByteArrayInvalidRangeAndCheck(
            3,
            0,
            "Invalid offset 3 < 0 or > 2"
        );
    }

    @Test
    public void testWriteByteArrayInvalidRangeFailsBeforeWritingFails3() {
        this.writeByteArrayInvalidRangeAndCheck(
            0,
            -1,
            "Invalid length -1 < 0 or > 2"
        );
    }

    @Test
    public void testWriteByteArrayInvalidRangeFailsBeforeWritingFails4() {
        this.writeByteArrayInvalidRangeAndCheck(
            1,
            2,
            "Invalid length 2 < 0 or > 1"
        );
    }

    @Test
    public void testWriteByteArrayInvalidRangeFailsBeforeWritingFails5() {
        this.writeByteArrayInvalidRangeAndCheck(
            1,
            Integer.MAX_VALUE,
            "Invalid length 2147483647 < 0 or > 1"
        );
    }

    private void writeByteArrayInvalidRangeAndCheck(final int off,
                                                    final int len,
                                                    final String expectedMessage) {
        this.writeAndCheck(
            (sdo) -> this.getMessageAndCheck(
                assertThrows(
                    IndexOutOfBoundsException.class,
                    () -> sdo.write(new byte[]{1, 2}, off, len)
                ),
                expectedMessage
            ),
            ""
        );
    }

    @Test
    public void testWriteByteArrayNullFails() {
        this.writeAndCheck(
            (sdo) -> {
                this.checkEquals(
                    "bytes",
                    assertThrows(
                        NullPointerException.class,
                        () -> sdo.write(null)
                    ).getMessage()
                );
                this.checkEquals(
                    "bytes",
                    assertThrows(
                        NullPointerException.class,
                        () -> sdo.write(null, 0, 0)
                    ).getMessage()
                );
            },
            ""
        );
    }

    @Test
    public void testWriteShort() {
        this.writeAndCheck(
            (sdo) -> sdo.writeShort((short) 0),
            "0"
        );
    }

    @Test
    public void testWriteShort2() {
        this.writeAndCheck(
            (sdo) -> sdo.writeShort((short) 123),
            "123"
        );
    }

    @Test
    public void testWriteShort3() {
        this.writeAndCheck(
            (sdo) -> sdo.writeShort((short) -1),
            "-1"
        );
    }

    @Test
    public void testWriteSeveralShorts() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeShort((short) 1);
                sdo.writeShort((short) 2);
                sdo.writeShort((short) 34);
            },
            "1,2,34"
        );
    }

    @Test
    public void testWriteInt() {
        this.writeAndCheck(
            (sdo) -> sdo.writeInt((int) 0),
            "0"
        );
    }

    @Test
    public void testWriteInt2() {
        this.writeAndCheck(
            (sdo) -> sdo.writeInt(-2),
            "-2"
        );
    }

    @Test
    public void testWriteInt3() {
        this.writeAndCheck(
            (sdo) -> sdo.writeInt(1),
            "1"
        );
    }

    @Test
    public void testWriteSeveralInts() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeInt(1);
                sdo.writeInt(2);
                sdo.writeInt(34);
            },
            "1,2,34"
        );
    }

    @Test
    public void testWriteLong() {
        this.writeAndCheck(
            (sdo) -> sdo.writeLong(0),
            "0"
        );
    }

    @Test
    public void testWriteLong2() {
        this.writeAndCheck(
            (sdo) -> sdo.writeLong(-2),
            "-2"
        );
    }

    @Test
    public void testWriteLong3() {
        this.writeAndCheck(
            (sdo) -> sdo.writeLong(1),
            "1"
        );
    }

    @Test
    public void testWriteSeveralLongs() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeLong(1L);
                sdo.writeLong(2L);
                sdo.writeLong(34L);
            },
            "1,2,34"
        );
    }

    @Test
    public void testWriteFloat() {
        this.writeAndCheck(
            (sdo) -> sdo.writeFloat(1.25f),
            "1.25"
        );
    }

    @Test
    public void testWriteSeveralFloats() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeFloat(1);
                sdo.writeFloat(2);
                sdo.writeFloat(34.5f);
            },
            "1,2,34.5"
        );
    }

    @Test
    public void testWriteDouble() {
        this.writeAndCheck(
            (sdo) -> sdo.writeDouble(1.25),
            "1.25"
        );
    }

    @Test
    public void testWriteSeveralDoubles() {
        this.writeAndCheck((sdo) -> {
            sdo.writeDouble(1);
            sdo.writeDouble(2);
            sdo.writeDouble(34.5);
        }, "1,2,34.5");
    }

    @Test
    public void testWriteChar() {
        this.writeAndCheck(
            (sdo) -> sdo.writeChar('A'),
            "A"
        );
    }

    @Test
    public void testWriteCharBackslash() {
        this.writeAndCheck(
            (sdo) -> sdo.writeChar('\\'),
            "\\"
        );
    }

    @Test
    public void testWriteCharComma() {
        this.writeAndCheck(
            (sdo) -> sdo.writeChar(','),
            ","
        );
    }

    @Test
    public void testWriteCharTab() {
        this.writeAndCheck(
            (sdo) -> sdo.writeChar('\t'),
            "\t"
        );
    }

    @Test
    public void testWriteSeveralChars() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeChar('A');
                sdo.writeChar('B');
                sdo.writeChar('C');
            },
            "ABC"
        );
    }

    @Test
    public void testWriteAllChars() {
        final StringBuilder b = new StringBuilder();
        final StringDataOutput out = StringDataOutput.with(b::append);
        final StringBuilder expected = new StringBuilder();

        for (int i = 0; i <= 127; i++) {
            final char c = (char) i;
            out.writeChar(c);
            expected.append(c);
        }

        this.toStringAndCheck(
            b,
            expected.toString()
        );
    }

    private final static String STRING = "abc123";

    @Test
    public void testWriteBytes() {
        this.writeAndCheck(
            (sdo) -> sdo.writeBytes(STRING),
            STRING
        );
    }

    @Test
    public void testWriteChars() {
        this.writeAndCheck(
            (sdo) -> sdo.writeChars(STRING),
            STRING
        );
    }

    @Test
    public void testWriteUTFWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> StringDataOutput.with((s) -> {
                    throw new UnsupportedOperationException();
                }
            ).writeUTF(null)
        );
    }

    @Test
    public void testWriteUTF() {
        this.writeAndCheck(
            (sdo) -> sdo.writeUTF(STRING),
            STRING
        );
    }

    @Test
    public void testWriteUTFComma() {
        this.writeAndCheck(
            (sdo) -> sdo.writeUTF(","),
            "\",\""
        );
    }

    @Test
    public void testWriteUTFCarriageReturn() {
        this.writeAndCheck(
            (sdo) -> sdo.writeUTF("\r"),
            "\"\r\""
        );
    }

    @Test
    public void testWriteUTFDoubleQuote() {
        this.writeAndCheck(
            (sdo) -> sdo.writeUTF("\""),
            "\"\"\"\""
        );
    }

    @Test
    public void testWriteUTFDoubleQuote2() {
        this.writeAndCheck(
            (sdo) -> sdo.writeUTF("hello\"world"),
            "\"hello\"\"world\""
        );
    }

    @Test
    public void testWriteUTFSeveral() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeUTF("A");
                sdo.writeUTF("B");
                sdo.writeUTF("C");
            },
            "A,B,C"
        );
    }

    @Test
    public void testWriteUTFSeveral2() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeUTF("A");
                sdo.writeUTF("\\");
                sdo.writeUTF("C");
            },
            "A,\\,C"
        );
    }

    @Test
    public void testWriteUTFSeveral3() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeUTF("A");
                sdo.writeUTF(",");
                sdo.writeUTF("C");
            },
            "A,\",\",C"
        );
    }

    @Test
    public void testWriteBooleanString() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeBoolean(true);
                sdo.writeBoolean(false);
                sdo.writeUTF("abc");
            },
            "10abc"
        );
    }

    @Test
    public void testWriteCharString() {
        this.writeAndCheck(
            (sdo) -> {
                sdo.writeChar('A');
                sdo.writeChar('B');
                sdo.writeUTF("xyz");
            },
            "ABxyz"
        );
    }

    private void writeAndCheck(final Consumer<StringDataOutput> dataOutput,
                               final String expected) {
        final StringBuilder text = new StringBuilder();
        final StringDataOutput stringDataOutput = StringDataOutput.with(text::append);
        dataOutput.accept(stringDataOutput);

        this.toStringAndCheck(
            text,
            expected
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        final Consumer<String> out = (s) -> {
        };
        this.toStringAndCheck(
            StringDataOutput.with(out),
            out.toString()
        );
    }

    // Class............................................................................................................

    @Override
    public Class<StringDataOutput> type() {
        return StringDataOutput.class;
    }
}
