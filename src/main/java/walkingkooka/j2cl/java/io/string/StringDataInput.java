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

import walkingkooka.InvalidCharacterException;
import walkingkooka.text.CharSequences;

import java.io.DataInput;
import java.io.EOFException;
import java.io.IOException;
import java.util.Objects;

/**
 * A {@link DataInput} that reads from a {@link String} encoded by {@link StringDataOutput}.
 * Some operations such as skipBytes and readLine will throw {@link UnsupportedOperationException}.
 */
final class StringDataInput implements DataInput {

    static StringDataInput with(final String source) {
        Objects.requireNonNull(source, "source");

        return new StringDataInput(source);
    }

    private StringDataInput(final String source) {
        super();
        this.source = source;
    }

    @Override
    public void readFully(final byte[] buffer) throws IOException {
        Objects.requireNonNull(buffer, "buffer");

        this.readFully(
            buffer,
            0,
            buffer.length
        );
    }

    @Override
    public void readFully(final byte[] buffer,
                          final int off,
                          final int len) throws IOException {
        Objects.requireNonNull(buffer, "buffer");

        final int bufferLength = buffer.length;
        if (off < 0 || off > bufferLength) {
            throw new IndexOutOfBoundsException("Invalid offset " + off + " < 0 or > " + bufferLength);
        }

        if (len < 0) {
            throw new IndexOutOfBoundsException("Invalid length " + len + " < 0");
        }

        final int last = off + len;
        if (last > bufferLength) {
            throw new IndexOutOfBoundsException("Invalid length " + len + " > " + (bufferLength - off));
        }

        int i = 0;
        while (i < len) {
            buffer[off + i] = this.readByte();
            i++;
        }
    }

    @Override
    public int skipBytes(final int n) throws IOException {
        int left = 0;

        while (left < n) {
            try {
                this.readByte();
            } catch (final EOFException ignore) {
                break;
            }
            left++;
        }

        return left;
    }

    @Override
    public boolean readBoolean() throws IOException {
        final boolean booleanValue;
        final char charValue = this.readChar();
        switch (charValue) {
            case StringDataInputDataOutput.FALSE:
                booleanValue = false;
                break;
            case StringDataInputDataOutput.TRUE:
                booleanValue = true;
                break;
            default:
                throw new IOException("Invalid boolean value " + CharSequences.quoteIfChars(charValue));
        }

        return booleanValue;
    }

    @Override
    public byte readByte() throws IOException {
        return Byte.parseByte(this.readNumberString());
    }

    @Override
    public int readUnsignedByte() throws IOException {
        final int value = this.readShort();
        if (value < 0 || value > 255) {
            throw new IOException("Invalid unsigned byte " + value);
        }
        return value;
    }

    @Override
    public short readShort() throws IOException {
        return Short.parseShort(this.readNumberString());
    }

    @Override
    public int readUnsignedShort() throws IOException {
        final int value = this.readInt();
        if (value < 0 || value > 0x10000) {
            throw new IOException("Invalid unsigned short " + value);
        }
        return value;
    }

    @Override
    public char readChar() throws IOException {
        final int offset = this.offset;
        final String source = this.source;
        final int end = source.length();

        if (offset == end) {
            throw new EOFException();
        }

        this.offset++;
        return source.charAt(offset);
    }

    @Override
    public int readInt() throws IOException {
        return Integer.parseInt(this.readNumberString());
    }

    @Override
    public long readLong() throws IOException {
        return Long.parseLong(this.readNumberString());
    }

    @Override
    public float readFloat() throws IOException {
        return Float.parseFloat(this.readNumberString());
    }

    @Override
    public double readDouble() throws IOException {
        return Double.parseDouble(this.readNumberString());
    }

    @Override
    public String readLine() throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public String readUTF() {
        return this.readString();
    }

    private String readNumberString() throws IOException {
        final int offset = this.offset;
        final String source = this.source;
        final int end = source.length();

        if (offset == end) {
            throw new EOFException();
        }

        int i = offset;
        String text;

        for (; ; ) {
            final char c = source.charAt(i);
            i++;
            if (',' == c) {
                text = source.substring(offset, i - 1);
                break;
            }
            if (end == i) {
                text = source.substring(offset, end);
                break;
            }
        }

        this.offset = i;
        return text;
    }

    private String readString() {
        int offset = this.offset;
        final String source = this.source;
        final int end = source.length();

        final String string;
        if (offset < end) {
            final StringBuilder text = new StringBuilder();

            final char first = source.charAt(offset);
            offset++;

            // double quoted token
            if ('"' == first) {
                // read until terminated by unescaped double quote

                char previous = 0;

                Exit:
                while (offset < end) {
                    char c = source.charAt(offset);
                    offset++;

                    // previous character might have been terminating double quote or escaped double quote
                    if ('"' == previous) {
                        switch (c) {
                            case '"': // escaped double quote
                                text.append(c);
                                previous = 0;
                                break;
                            case ',': // terminated double quote
                                break Exit;
                            default:
                                throw new InvalidCharacterException(
                                    source,
                                    offset - 1
                                );
                        }
                    } else {
                        // terminating or escaping double quote
                        if ('"' != c) {
                            text.append(c);
                        }
                        previous = c;
                    }
                }
            } else {
                final char terminator = StringDataInputDataOutput.DELIMITER_SEPARATED_VALUES_KIND.character();

                // could be empty string
                if(terminator != first) {
                    text.append(first);

                    // read until terminated by comma, no escaping
                    while (offset < end) {
                        final char c = source.charAt(offset);
                        offset++;

                        if (terminator == c) {
                            break;
                        }
                        text.append(c);
                    };
                }
            }

            this.offset = offset;
            string = text.toString();
        } else {
            string = "";
        }

        return string;
    }

    private final String source;

    private int offset;

    @Override
    public String toString() {
        final String source = this.source;
        final int offset = this.offset;
        return offset < source.length() ?
            source.substring(offset) :
            "";
    }
}
