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
import walkingkooka.collect.list.Lists;
import walkingkooka.reflect.PackagePrivateClassTesting;
import walkingkooka.reflect.ThrowableTesting;

import java.io.EOFException;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class StringDataInputTest implements PackagePrivateClassTesting<StringDataInput>,
    ThrowableTesting,
    ToStringTesting {

    @Test
    public void testWithNullSourceFails() {
        assertThrows(
            NullPointerException.class,
            () -> StringDataInput.with(null)
        );
    }

    @Test
    public void testReadBoolean() throws IOException {
        this.checkEquals(
            false,
            StringDataInput.with("0")
                .readBoolean()
        );
    }

    @Test
    public void testReadBoolean2() throws IOException {
        this.checkEquals(
            true,
            StringDataInput.with("1")
                .readBoolean()
        );
    }

    // readByte.........................................................................................................

    @Test
    public void testReadByte() throws IOException {
        this.readByteAndCheck(
            StringDataInput.with("00"),
            (byte) 0
        );
    }

    @Test
    public void testReadByte2() throws IOException {
        this.readByteAndCheck(
            StringDataInput.with("01"),
            (byte) 1
        );
    }

    @Test
    public void testReadByte3() throws IOException {
        this.readByteAndCheck(
            StringDataInput.with("-1"),
            (byte) -1
        );
    }

    @Test
    public void testReadSeveralBytes() throws IOException {
        final StringDataInput data = StringDataInput.with("1,2,3");
        this.checkEquals((byte) 1, data.readByte());
        this.checkEquals((byte) 2, data.readByte());
        this.checkEquals((byte) 3, data.readByte());
    }

    private void readByteAndCheck(final StringDataInput stringDataInput,
                                  final byte expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readByte()
        );
    }

    // readUnsignedByte.................................................................................................

    @Test
    public void testReadUnsignedByte() throws IOException {
        this.readUnsignedByteAndCheck(
            StringDataInput.with("00"),
            0
        );
    }

    @Test
    public void testReadUnsignedByte2() throws IOException {
        this.readUnsignedByteAndCheck(
            StringDataInput.with("1"),
            1
        );
    }

    @Test
    public void testReadUnsignedByte3() throws IOException {
        this.readUnsignedByteAndCheck(
            StringDataInput.with("255"),
            0xff
        );
    }

    @Test
    public void testReadSeveralUnsignedBytes() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("1,2,3");

        this.readUnsignedByteAndCheck(
            stringDataInput,
            1
        );
        this.readUnsignedByteAndCheck(
            stringDataInput,
            2
        );
        this.readUnsignedByteAndCheck(
            stringDataInput,
            3
        );
    }

    private void readUnsignedByteAndCheck(final StringDataInput stringDataInput,
                                          final int expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readUnsignedByte()
        );
    }

    @Test
    public void testReadUnsignedByteFails() {
        assertThrows(
            IOException.class,
            () -> StringDataInput.with("-1")
                .readUnsignedByte()
        );
    }

    @Test
    public void testReadUnsignedByteFails2() {
        assertThrows(
            IOException.class,
            () -> StringDataInput.with("256")
                .readUnsignedByte()
        );
    }

    // readShort........................................................................................................

    @Test
    public void testReadShort() throws IOException {
        this.readShortAndCheck(
            StringDataInput.with("0"),
            (short) 0
        );
    }

    @Test
    public void testReadShort2() throws IOException {
        this.readShortAndCheck(
            StringDataInput.with("1"),
            (short) 1
        );
    }

    @Test
    public void testReadShort3() throws IOException {
        this.readShortAndCheck(
            StringDataInput.with("123"),
            (short) 123
        );
    }

    @Test
    public void testReadSeveralShorts() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("1,2,3");

        this.readShortAndCheck(
            stringDataInput,
            (short) 1
        );
        this.readShortAndCheck(
            stringDataInput,
            (short) 2
        );
        this.readShortAndCheck(
            stringDataInput,
            (short) 3
        );
    }

    private void readShortAndCheck(final StringDataInput stringDataInput,
                                   final short expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readShort()
        );
    }

    // readUnsignedShort................................................................................................

    @Test
    public void testReadUnsignedShort() throws IOException {
        this.readUnsignedShortAndCheck(
            StringDataInput.with("00"),
            0
        );
    }

    @Test
    public void testReadUnsignedShort2() throws IOException {
        this.readUnsignedShortAndCheck(
            StringDataInput.with("1"),
            1
        );
    }

    @Test
    public void testReadUnsignedShort3() throws IOException {
        this.readUnsignedShortAndCheck(
            StringDataInput.with("255"),
            0xff
        );
    }

    @Test
    public void testReadUnsignedShort0xffff() throws IOException {
        this.readUnsignedShortAndCheck(
            StringDataInput.with("" + 0xffff),
            0xffff
        );
    }

    @Test
    public void testReadSeveralUnsignedShorts() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("1,2,3");

        this.readUnsignedShortAndCheck(
            stringDataInput,
            1
        );
        this.readUnsignedShortAndCheck(
            stringDataInput,
            2
        );
        this.readUnsignedShortAndCheck(
            stringDataInput,
            3
        );
    }

    private void readUnsignedShortAndCheck(final StringDataInput stringDataInput,
                                           final int expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readUnsignedShort()
        );
    }

    @Test
    public void testReadUnsignedShortFails() {
        assertThrows(
            IOException.class,
            () -> StringDataInput.with("-1")
                .readUnsignedShort()
        );
    }

    @Test
    public void testReadUnsignedShortFails2() {
        assertThrows(
            IOException.class,
            () -> StringDataInput.with("65537")
                .readUnsignedShort()
        );
    }

    // readInt..........................................................................................................

    @Test
    public void testReadInt() throws IOException {
        this.readIntAndCheck(
            StringDataInput.with("00"),
            (int) 0
        );
    }

    @Test
    public void testReadInt2() throws IOException {
        this.readIntAndCheck(
            StringDataInput.with("01"),
            1
        );
    }

    @Test
    public void testReadInt3() throws IOException {
        this.readIntAndCheck(
            StringDataInput.with("-1"),
            -1
        );
    }

    @Test
    public void testReadIntMinValue() throws IOException {
        this.readIntAndCheck(
            StringDataInput.with("" + Integer.MIN_VALUE),
            Integer.MIN_VALUE
        );
    }

    @Test
    public void testReadIntMaxValue() throws IOException {
        this.readIntAndCheck(
            StringDataInput.with("" + Integer.MAX_VALUE),
            Integer.MAX_VALUE
        );
    }

    @Test
    public void testReadSeveralInts() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("1,2,3");

        this.readIntAndCheck(
            stringDataInput,
            1
        );
        this.readIntAndCheck(
            stringDataInput,
            2
        );
        this.readIntAndCheck(
            stringDataInput,
            3
        );
    }

    private void readIntAndCheck(final StringDataInput stringDataInput,
                                 final int expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readInt()
        );
    }

    // readLong........................................................................................................

    @Test
    public void testReadLong() throws IOException {
        this.readLongAndCheck(
            StringDataInput.with("0"),
            0
        );
    }

    @Test
    public void testReadLong2() throws IOException {
        this.readLongAndCheck(
            StringDataInput.with("1"),
            1
        );
    }

    @Test
    public void testReadLongMinValue() throws IOException {
        this.readLongAndCheck(
            StringDataInput.with("" + Long.MIN_VALUE),
            Long.MIN_VALUE
        );
    }

    @Test
    public void testReadLongMaxValue() throws IOException {
        this.readLongAndCheck(
            StringDataInput.with("" + Long.MAX_VALUE),
            Long.MAX_VALUE
        );
    }

    @Test
    public void testReadSeveralLongs() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("1,2,3");

        this.readLongAndCheck(
            stringDataInput,
            1
        );
        this.readLongAndCheck(
            stringDataInput,
            2
        );
        this.readLongAndCheck(
            stringDataInput,
            3
        );
    }

    private void readLongAndCheck(final StringDataInput stringDataInput,
                                  final long expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readLong()
        );
    }

    // readFloat........................................................................................................

    @Test
    public void testReadFloat() throws IOException {
        this.readFloatAndCheck(
            StringDataInput.with("0"),
            0
        );
    }

    @Test
    public void testReadFloat2() throws IOException {
        this.readFloatAndCheck(
            StringDataInput.with("1.5"),
            1.5f
        );
    }

    @Test
    public void testReadFloat3() throws IOException {
        this.readFloatAndCheck(
            StringDataInput.with("-1.5"),
            -1.5f
        );
    }

    @Test
    public void testReadFloatMinValue() throws IOException {
        this.readFloatAndCheck(
            StringDataInput.with("" + Float.MIN_VALUE),
            Float.MIN_VALUE
        );
    }

    @Test
    public void testReadFloatMaxValue() throws IOException {
        this.readFloatAndCheck(
            StringDataInput.with("" + Float.MAX_VALUE),
            Float.MAX_VALUE
        );
    }

    @Test
    public void testReadSeveralFloats() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("1.5,2.5,3.5");

        this.readFloatAndCheck(
            stringDataInput,
            1.5f
        );
        this.readFloatAndCheck(
            stringDataInput,
            2.5f
        );
        this.readFloatAndCheck(
            stringDataInput,
            3.5f
        );
    }

    private void readFloatAndCheck(final StringDataInput stringDataInput,
                                   final float expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readFloat()
        );
    }

    // readDouble.......................................................................................................

    @Test
    public void testReadDouble() throws IOException {
        this.readDoubleAndCheck(
            StringDataInput.with("0"),
            0
        );
    }

    @Test
    public void testReadDouble2() throws IOException {
        this.readDoubleAndCheck(
            StringDataInput.with("1.5"),
            1.5
        );
    }

    @Test
    public void testReadDouble3() throws IOException {
        this.readDoubleAndCheck(
            StringDataInput.with("-1.5"),
            -1.5
        );
    }

    @Test
    public void testReadSeveralDoubles() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("1.5,2.5,3.5");

        this.readDoubleAndCheck(
            stringDataInput,
            1.5
        );
        this.readDoubleAndCheck(
            stringDataInput,
            2.5
        );
        this.readDoubleAndCheck(
            stringDataInput,
            3.5
        );
    }

    private void readDoubleAndCheck(final StringDataInput stringDataInput,
                                    final double expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readDouble()
        );
    }

    // readChar.........................................................................................................

    @Test
    public void testReadChar() throws IOException {
        this.readCharAndCheck(
            StringDataInput.with("A123"),
            'A'
        );
    }

    @Test
    public void testReadCharCarriageReturn() throws IOException {
        this.readCharAndCheck(
            StringDataInput.with("\r123"),
            '\r'
        );
    }

    @Test
    public void testReadCharNewLine() throws IOException {
        this.readCharAndCheck(
            StringDataInput.with("\n123"),
            '\n'
        );
    }

    @Test
    public void testReadSeveralChars() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("A\nC");

        this.readCharAndCheck(
            stringDataInput,
            'A'
        );
        this.readCharAndCheck(
            stringDataInput,
            '\n'
        );
        this.readCharAndCheck(
            stringDataInput,
            'C'
        );
    }

    private void readCharAndCheck(final StringDataInput stringDataInput,
                                  final char expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readChar()
        );
    }

    // readUTF..........................................................................................................

    @Test
    public void testReadUTFEmpty() throws IOException {
        this.readUTFAndCheck(
            StringDataInput.with(""),
            ""
        );
    }

    @Test
    public void testReadUTFEmptyString() throws IOException {
        this.readUTFAndCheck(
            StringDataInput.with(","),
            ""
        );
    }

    @Test
    public void testReadUTFOneCharacter() throws IOException {
        this.readUTFAndCheck(
            StringDataInput.with("A"),
            "A"
        );
    }

    @Test
    public void testReadUTFNonEmptyString() throws IOException {
        this.readUTFAndCheck(
            StringDataInput.with("ABC123"),
            "ABC123"
        );
    }

    @Test
    public void testReadUTFQuoted() throws IOException {
        this.readUTFAndCheck(
            StringDataInput.with("\"ABC,123\""),
            "ABC,123"
        );
    }

    @Test
    public void testReadUTFQuotedEscapedDoubleQuotes() throws IOException {
        this.readUTFAndCheck(
            StringDataInput.with("\"ABC\"\"123\""),
            "ABC\"123"
        );
    }

    @Test
    public void testReadUTFUnquotedThenQuoted() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("a,\"b\"");

        this.readUTFAndCheck(
            stringDataInput,
            "a"
        );
        this.readUTFAndCheck(
            stringDataInput,
            "b"
        );
    }

    @Test
    public void testReadUTFQuotedThenUnquoted() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("\"a\",b");

        this.readUTFAndCheck(
            stringDataInput,
            "a"
        );
        this.readUTFAndCheck(
            stringDataInput,
            "b"
        );
    }

    @Test
    public void testReadUTFQuotedThenUnquoted2() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("\"ab\",cd");

        this.readUTFAndCheck(
            stringDataInput,
            "ab"
        );
        this.readUTFAndCheck(
            stringDataInput,
            "cd"
        );
    }

    @Test
    public void testReadUTFQuotedThenUnquoted3() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("\"a,b\",cd");

        this.readUTFAndCheck(
            stringDataInput,
            "a,b"
        );
        this.readUTFAndCheck(
            stringDataInput,
            "cd"
        );
    }

    @Test
    public void testReadUTFSeveral() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("a,,\"cd\",\"ef,,g\",\"hello\"\"123\",999");

        this.readUTFAndCheck(
            stringDataInput,
            "a"
        );
        this.readUTFAndCheck(
            stringDataInput,
            ""
        );
        this.readUTFAndCheck(
            stringDataInput,
            "cd"
        );
        this.readUTFAndCheck(
            stringDataInput,
            "ef,,g"
        );
        this.readUTFAndCheck(
            stringDataInput,
            "hello\"123"
        );
        this.readUTFAndCheck(
            stringDataInput,
            "999"
        );
    }

    private void readUTFAndCheck(final StringDataInput stringDataInput,
                                 final String expected) throws IOException {
        this.checkEquals(
            expected,
            stringDataInput.readUTF()
        );
    }

    // roundtrip........................................................................................................

    @Test
    public void testWriteAndRead() throws IOException {
        final List<String> data = Lists.of(
            "a",
            "",
            ",",
            "\"Hello\"",
            "before\"middle\"after"
        );

        final StringBuilder written = new StringBuilder();
        final StringDataOutput stringDataOutput = StringDataOutput.with(written::append);

        for(final String string : data) {
            stringDataOutput.writeUTF(string);
        }

        final StringDataInput stringDataInput = StringDataInput.with(
            written.toString()
        );

        for(final String string : data) {
            this.readUTFAndCheck(
                stringDataInput,
                string
            );
        }
    }

    // skipBytes........................................................................................................

    @Test
    public void testSkipBytesWithZero() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("123");
        stringDataInput.skipBytes(0);

        this.readByteAndCheck(
            stringDataInput,
            (byte) 123
        );
    }

    @Test
    public void testSkipBytesWithMoreThanAvailable() throws IOException {
        final StringReader stringReader = new StringReader("123456");
        this.checkEquals(
            6L,
            stringReader.skip(7)
        );

        final StringDataInput stringDataInput = StringDataInput.with("11,22,33");
        this.skipBytesAndCheck(
            stringDataInput,
            4,
            3
        );
    }

    @Test
    public void testSkipBytesWithOne() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("11,22,33");

        this.skipBytesAndCheck(
            stringDataInput,
            1
        );

        this.readByteAndCheck(
            stringDataInput,
            (byte) 22
        );
    }

    @Test
    public void testSkipBytesWithMany() throws IOException {
        final StringDataInput stringDataInput = StringDataInput.with("11,22,33,44,55");
        this.skipBytesAndCheck(
            stringDataInput,
            3
        );
        this.readByteAndCheck(
            stringDataInput,
            (byte) 44
        );
        this.readByteAndCheck(
            stringDataInput,
            (byte) 55
        );
    }

    private void skipBytesAndCheck(final java.io.DataInput dataInput,
                                   final int skip) throws IOException {
        this.skipBytesAndCheck(
            dataInput,
            skip,
            skip
        );
    }

    private void skipBytesAndCheck(final java.io.DataInput dataInput,
                                   final int skip,
                                   final int expected) throws IOException {
        this.checkEquals(
            expected,
            dataInput.skipBytes(skip),
            dataInput::toString
        );
    }

    // readFully........................................................................................................

    @Test
    public void testReadFullyWithBufferFails() {
        assertThrows(
            NullPointerException.class,
            () -> StringDataInput.with("")
                .readFully(
                    null,
                    -1,
                    0
                )
        );
    }

    @Test
    public void testReadFullyWithNegativeOffsetFails() {
        this.getMessageAndCheck(
            assertThrows(
                IndexOutOfBoundsException.class,
                () -> StringDataInput.with("")
                    .readFully(
                        new byte[0],
                        -1,
                        0
                    )
            ),
            "Invalid offset -1 < 0 or > 0"
        );
    }

    @Test
    public void testReadFullyWithNegativeLengthFails() {
        this.getMessageAndCheck(
            assertThrows(
                IndexOutOfBoundsException.class,
                () -> StringDataInput.with("")
                    .readFully(
                        new byte[0],
                        0,
                        -1
                    )
            ),
            "Invalid length -1 < 0"
        );
    }

    @Test
    public void testReadFullyWithInvalidLengthFails() {
        this.getMessageAndCheck(
            assertThrows(
                IndexOutOfBoundsException.class,
                () -> StringDataInput.with("")
                    .readFully(
                        new byte[10],
                        4,
                        7
                    )
            ),
            "Invalid length 7 > 6"
        );
    }

    @Test
    public void testReadFullyWithInvalidLengthFails2() {
        this.getMessageAndCheck(
            assertThrows(
                IndexOutOfBoundsException.class,
                () -> StringDataInput.with("")
                    .readFully(
                        new byte[1],
                        0,
                        2
                    )
            ),
            "Invalid length 2 > 1"
        );
    }

    @Test
    public void testReadFullyWithEofFails() {
        assertThrows(
            EOFException.class,
            () -> StringDataInput.with("11")
                .readFully(
                    new byte[2],
                    0,
                    2
                )
        );
    }

    @Test
    public void testReadFullyWithZeroLength() throws IOException {
        this.readFullyAndCheck(
            StringDataInput.with("11,22,33,44"),
            new byte[10],
            0,
            0,
            new byte[10]
        );
    }

    @Test
    public void testReadFully() throws IOException {
        this.readFullyAndCheck(
            StringDataInput.with("11,22,33,44"),
            new byte[1],
            0,
            1,
            new byte[]{
                11
            }
        );
    }

    @Test
    public void testReadFully2() throws IOException {
        this.readFullyAndCheck(
            StringDataInput.with("11,22,33,44"),
            new byte[3],
            0,
            1,
            new byte[]{
                11,
                0,
                0
            }
        );
    }

    @Test
    public void testReadFullyEntireBuffer() throws IOException {
        this.readFullyAndCheck(
            StringDataInput.with("11,22,33,44"),
            new byte[3],
            0,
            3,
            new byte[]{
                11,
                22,
                33
            }
        );
    }

    @Test
    public void testReadFullyWithOffset() throws IOException {
        this.readFullyAndCheck(
            StringDataInput.with("11,22,33,44"),
            new byte[3],
            1,
            1,
            new byte[]{
                0,
                11,
                0
            }
        );
    }

    @Test
    public void testReadFullyWithOffset2() throws IOException {
        this.readFullyAndCheck(
            StringDataInput.with("11,22,33,44"),
            new byte[3],
            1,
            2,
            new byte[]{
                0,
                11,
                22
            }
        );
    }

    private void readFullyAndCheck(final StringDataInput stringDataInput,
                                   final byte[] buffer,
                                   final int offset,
                                   final int length,
                                   final byte[] expected) throws IOException {
        stringDataInput.readFully(
            buffer,
            offset,
            length
        );

        this.checkEquals(
            expected,
            buffer
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        final String source = "abc123";
        this.toStringAndCheck(
            StringDataInput.with(source),
            source
        );
    }

    @Test
    public void testToStringAfterReads() throws Exception {
        final String source = "11abc123";
        final StringDataInput data = StringDataInput.with(source);
        data.readBoolean();
        data.readBoolean();

        this.toStringAndCheck(
            data,
            "abc123"
        );
    }

    @Test
    public void testToStringWhenEmpty() throws Exception {
        final String source = "11";
        final StringDataInput data = StringDataInput.with(source);
        data.readBoolean();
        data.readBoolean();

        this.toStringAndCheck(
            data,
            ""
        );
    }

    // Class............................................................................................................

    @Override
    public Class<StringDataInput> type() {
        return StringDataInput.class;
    }
}
