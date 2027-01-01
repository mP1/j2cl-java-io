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

import java.io.DataOutput;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A {@link DataOutput} that writes a {@link String} that can be consumed by {@link StringDataInput}.
 * The factory is typically given a {@link StringBuilder#append(String)} which is filled as stuff is written.
 * <p>
 * The stream carries no type tags. Read the values in the same order and with the same types as they were written.
 * <ul>
 *     <li>A boolean occupies one character ({@code 1} for true or {@code 0} for false).
 *     A char is written literally, even when it is a comma. Neither requires a separator after it.</li>
 *     <li>Integers are written as signed decimal text. Floats are widened to doubles.
 *     Double values use {@link Double#toString(double)} with every {@code .0} removed.</li>
 *     <li>{@code writeUTF}, {@code writeChars} and {@code writeBytes} escape each comma as {@code \,}
 *     and each backslash as {@code \\}.</li>
 * </ul>
 * A number or string is followed by a comma only if another value is written.
 * For example, the following calls produce {@code 1X42,a\,b\\c,0}.
 * <pre>{@code
 * output.writeBoolean(true);
 * output.writeChar('X');
 * output.writeInt(42);
 * output.writeUTF("a,b\\c");
 * output.writeBoolean(false);
 * }</pre>
 */
final class StringDataOutput implements DataOutput {

    static StringDataOutput with(final Consumer<String> output) {
        Objects.requireNonNull(output, "output");

        return new StringDataOutput(output);
    }

    private StringDataOutput(final Consumer<String> output) {
        super();
        this.output = output;
    }

    @Override
    public void write(final int bytes) {
        this.writeByte(bytes);
    }

    @Override
    public void write(final byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");

        this.write(
            bytes,
            0,
            bytes.length
        );
    }

    @Override
    public void write(final byte[] bytes,
                      final int off,
                      final int len) {
        Objects.requireNonNull(bytes, "bytes");

        final int size = bytes.length;
        if (off < 0 || off > size) {
            throw new IndexOutOfBoundsException("Invalid offset " + off + " < 0 or > " + size);
        }

        final int remaining = size - off;
        if (len < 0 || len > remaining) {
            throw new IndexOutOfBoundsException("Invalid length " + len + " < 0 or > " + remaining);
        }

        final int end = off + len;
        for (int i = off; i < end; i++) {
            this.writeByte(bytes[i]);
        }
    }

    @Override
    public void writeBoolean(final boolean v) {
        this.writeChar(
            v ?
                StringDataInputDataOutput.TRUE :
                StringDataInputDataOutput.FALSE
        );
    }

    @Override
    public void writeByte(final int v) {
        this.writeShort((byte) v);
    }

    @Override
    public void writeShort(final int v) {
        this.writeInt((short) v);
    }

    @Override
    public void writeChar(final int v) {
        this.writeString(
            String.valueOf((char) v),
            false
        ); // assumes char not code point
    }

    @Override
    public void writeInt(final int v) {
        this.writeString(
            Integer.toString(v),
            true
        );
    }

    @Override
    public void writeLong(final long v) {
        this.writeString(
            Long.toString(v),
            true
        );
    }

    @Override
    public void writeFloat(final float v) {
        this.writeDouble(v);
    }

    @Override
    public void writeDouble(final double v) {
        this.writeString(
            Double.toString(v)
                .replace(
                    ".0",
                    ""
                ),
            true
        );
    }

    @Override
    public void writeBytes(final String s) {
        this.writeChars(s);
    }

    @Override
    public void writeChars(final String s) {
        this.writeUTF(s);
    }

    /**
     * Writing of nulls is not supported and will throw a {@link NullPointerException}.
     */
    @Override
    public void writeUTF(final String s) {
        Objects.requireNonNull(s, "string");

        this.writeString(
            StringDataInputDataOutput.DELIMITER_SEPARATED_VALUES_KIND.escape(s),
            true // separatorRequiredAfter
        );
    }

    private void writeString(final String s,
                             final boolean separatorRequiredAfter) {
        if (this.separatorRequired) {
            this.output.accept(
                StringDataInputDataOutput.DELIMITER_SEPARATED_VALUES_KIND.toString()
            );
        }
        this.separatorRequired = separatorRequiredAfter;

        this.output.accept(s);
    }

    private boolean separatorRequired;
    private final Consumer<String> output;

    @Override
    public String toString() {
        return this.output.toString();
    }
}
