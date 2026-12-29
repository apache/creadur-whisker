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
package org.apache.creadur.whisker.out.velocity;

import static org.apache.creadur.whisker.app.ConfigurationBuilder.aConfiguration;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.apache.creadur.whisker.app.Result;
import org.apache.creadur.whisker.model.Descriptor;
import org.apache.creadur.whisker.model.License;
import org.apache.creadur.whisker.model.Organisation;
import org.apache.creadur.whisker.model.WithinDirectory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestNoticeGeneration {

    StringResultWriterFactory writerFactory;
    LoggingVelocityEngine subject;
    License primaryLicense = new License(false, "This is the license text", Collections.<String> emptyList(), "example.org", "http://example.org", "Example License");
    String primaryOrg = "example.org";
    String primaryNotice = "The primary notice.";
    Collection<WithinDirectory> contents = new ArrayList<WithinDirectory>();
    Map<String, License> licenses = new HashMap<String, License>();
    Map<String, String> notices = new HashMap<String, String>();
    Map<String, Organisation> organisations = new HashMap<String, Organisation>();

    @BeforeEach
    void setUp() {
        writerFactory = new StringResultWriterFactory();
        subject = new LoggingVelocityEngine();
        primaryLicense.storeIn(licenses);
    }

    @Test
    void thatWhenThereAreNoThirdPartyNoticesHeaderIsNotShown() throws Exception {
        Descriptor work =
                new Descriptor(primaryLicense, primaryOrg,  primaryNotice,
                        licenses, notices, organisations, contents);

        subject.generate(work, writerFactory, aConfiguration().build());

        assertThat(writerFactory.requestsFor(Result.NOTICE)).as("Only one request for NOTICE writer").isEqualTo(1);
        assertThat(writerFactory.firstOutputFor(Result.NOTICE).trim())
            .as("When no third party notices, expect that only the primary notice is output")
            .isEqualTo(primaryNotice);
    }

    @Test
    void thatNoticeOutputIsSkippedWhenThereAreNoNotices() throws Exception {
        Descriptor work =
                new Descriptor(primaryLicense, primaryOrg,  "",
                        licenses, notices, organisations, contents);

        subject.generate(work, writerFactory, aConfiguration().build());

        assertThat(writerFactory.requestsFor(Result.NOTICE)).as("No requests for NOTICE writer").isZero();
    }
}
