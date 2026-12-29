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
package org.apache.creadur.whisker.it;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestNoLineContainsCheck {

    private static final String CHECKED_FOR_VALUE = "some value";

    NoLineContainsCheck subject;
    Results results;

    @BeforeEach
    void setUp() {
        subject = new NoLineContainsCheck(CHECKED_FOR_VALUE);
        results = new Results();
    }

    @Test
    void nullLine() {
        subject.check(null);
        assertThat(subject.hasPassed()).isTrue();
        subject.report(results);
        assertThat(results.hasFailed()).isFalse();
        assertThat(results.collate()).isNull();
    }

    @Test
    void differentLine() {
        subject.check("something different");
        assertThat(subject.hasPassed()).isTrue();
        subject.report(results);
        assertThat(results.hasFailed()).isFalse();
        assertThat(results.collate()).isNull();
    }

    @Test
    void sameLine() {
        subject.check(CHECKED_FOR_VALUE);
        assertThat(subject.hasPassed()).isFalse();
        subject.report(results);
        assertThat(results.hasFailed()).isTrue();
        assertThat(results.collate()).contains(NoLineContainsCheck.WARNING + CHECKED_FOR_VALUE);
    }

    @Test
    void lineContainingText() {
        subject.check("prefix " + CHECKED_FOR_VALUE + " suffix");
        assertThat(subject.hasPassed()).isFalse();
        subject.report(results);
        assertThat(results.hasFailed()).isTrue();
        assertThat(results.collate()).contains(NoLineContainsCheck.WARNING + CHECKED_FOR_VALUE);
    }
}
