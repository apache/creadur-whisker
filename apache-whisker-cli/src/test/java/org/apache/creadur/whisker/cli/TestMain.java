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
package org.apache.creadur.whisker.cli;

import static org.assertj.core.api.Assertions.assertThat;

import org.apache.commons.cli.ParseException;
import org.apache.creadur.whisker.app.Whisker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TestMain {

    Main subject;

    @BeforeEach
    void setUp() {
       subject = new Main(new Whisker());
    }

    @Test
    void isHelpHelp() throws ParseException {
        assertThat(subject.printHelp(args("--help"))).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"--generate", "--audit", "--skeleton"})
    void isNotHelp(final String option) throws ParseException {
        assertThat(subject.printHelp(args(option))).isFalse();
    }

    private String[] args(String ...strings) {
        return strings;
    }
}
