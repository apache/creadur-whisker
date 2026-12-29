/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 *  to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 *  with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.creadur.whisker.app.out;

import static org.junit.Assert.assertArrayEquals;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;

import org.apache.creadur.whisker.app.Result;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class TestWriteResultsIntoDirectoryFactory {

    private static final String TEXT = "Copyright \u00a9 J\u00fcrgen";

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void writesUtf8RegardlessOfDefaultCharset() throws IOException {
        checkWrittenWith("UTF-8");
    }

    @Test
    public void writesLatin1RegardlessOfDefaultCharset() throws IOException {
        checkWrittenWith("ISO-8859-1");
    }

    private void checkWrittenWith(final String encoding) throws IOException {
        final File directory = folder.getRoot();
        try (Writer writer = new WriteResultsIntoDirectoryFactory(directory, encoding).writerFor(Result.LICENSE)) {
            writer.write(TEXT);
        }
        assertArrayEquals(TEXT.getBytes(encoding),
                Files.readAllBytes(Result.LICENSE.within(directory).toPath()));
    }
}
