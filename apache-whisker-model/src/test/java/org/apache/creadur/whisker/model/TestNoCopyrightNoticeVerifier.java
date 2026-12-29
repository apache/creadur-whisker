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
package org.apache.creadur.whisker.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestNoCopyrightNoticeVerifier {

    NoCopyrightNoticeVerifier subject;

    @BeforeEach
    void setUp() {
        subject = new NoCopyrightNoticeVerifier();
    }

    @Test
    void withLicenseNoCopyrightNotice() {
        new WithLicenseBuilderForTesting().withNoCopyrightNotice().build().accept(subject);
        assertThat(subject.isCopyrightNoticePresent()).isFalse();
    }

    @Test
    void withLicenseWithCopyrightNotice() {
        new WithLicenseBuilderForTesting().withCopyrightNotice().build().accept(subject);
        assertThat(subject.isCopyrightNoticePresent()).isTrue();
    }
}
