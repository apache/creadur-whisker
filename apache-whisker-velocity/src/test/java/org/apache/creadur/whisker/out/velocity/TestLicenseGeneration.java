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

import org.apache.creadur.whisker.app.Result;
import org.apache.creadur.whisker.model.Descriptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestLicenseGeneration {

    StringResultWriterFactory writerFactory;
    LoggingVelocityEngine subject;
    DescriptorBuilderForTesting builder;

    @BeforeEach
    void setUp() {
        writerFactory = new StringResultWriterFactory();
        subject = new LoggingVelocityEngine();
        builder = new DescriptorBuilderForTesting();
    }

    @Test
    void thatWhenThereAreNoThirdPartyContentsFooterIsNotShown() throws Exception {
        Descriptor work = builder.build();

        subject.generate(work, writerFactory, aConfiguration().build());

        assertThat(work.isPrimaryOnly()).as("Check that work is suitable for this test").isTrue();
        assertThat(writerFactory.requestsFor(Result.LICENSE)).as("Only one request for LICENSE writer").isEqualTo(1);
        assertThat(writerFactory.firstOutputFor(Result.LICENSE).trim())
            .as("When no third party contents, expect that only the license text is output")
            .isEqualTo(builder.getPrimaryLicenseText());
    }

    @Test
    void thatFooterIsShownWhenThereAreThirdPartyContents() throws Exception {
        Descriptor work = builder.withPrimaryLicenseAndThirdPartyOrgInDirectory("lib").build();

        assertThat(work.isPrimaryOnly()).as("Check that work is suitable for this test").isFalse();

        subject.generate(work, writerFactory, aConfiguration().build());

        assertThat(writerFactory.requestsFor(Result.LICENSE)).as("Only one request for LICENSE writer").isEqualTo(1);
        assertThat(writerFactory.firstOutputFor(Result.LICENSE))
            .as("Expect information when third party contents present")
            .contains("This distribution contains third party resources.");
    }

    @Test
    void secondaryCopyrightNoticeForPrimaryLicense() throws Exception {
        subject.generate(
                builder
                .withSecondaryCopyrightNotice()
                .withPrimaryCopyrightNotice()
                .withPrimaryLicenseAndOrgInDirectory("lib").build(), writerFactory, aConfiguration().build());

        assertThat(writerFactory.requestsFor(Result.LICENSE)).as("Only one request for LICENSE writer").isEqualTo(1);
        assertThat(writerFactory.firstOutputFor(Result.LICENSE))
            .as("Expect secondary copyright to be presented")
            .contains(builder.getSecondaryCopyright());
        verifyThatResourceNameIsWritten();
    }

    private void verifyThatResourceNameIsWritten() {
        assertThat(writerFactory.firstOutputFor(Result.LICENSE))
            .as("Expect resource to be indicated")
            .contains(builder.getResourceName());
    }

    private void verifyThatResourceNameIsNotWritten() {
        assertThat(writerFactory.firstOutputFor(Result.LICENSE))
            .as("Expect resource not to be indicated")
            .doesNotContain(builder.getResourceName());
    }

    @Test
    void primaryOrganisationSecondaryLicense() throws Exception {
        subject.generate(
                builder.withSecondaryLicensePrimaryOrganisationInDirectory("lib").build(),
                writerFactory, aConfiguration().build());
        assertThat(writerFactory.requestsFor(Result.LICENSE)).as("Only one request for LICENSE writer").isEqualTo(1);

        verifyThatResourceNameIsWritten();
    }

    @Test
    void ignorePrimaryOrganisationPrimaryLicense() throws Exception {
        subject.generate(
                builder.withPrimaryLicenseAndOrgInDirectory("lib").build(),
                writerFactory, aConfiguration().build());
        assertThat(writerFactory.requestsFor(Result.LICENSE)).as("Only one request for LICENSE writer").isEqualTo(1);
        verifyThatResourceNameIsNotWritten();
    }

    @Test
    void ignorePrimaryOrganisationPrimaryLicensePrimaryCopyrightNotice() throws Exception {
        subject.generate(
                builder
                    .withPrimaryCopyrightNotice()
                    .withPrimaryLicenseAndOrgInDirectory("lib")
                    .build(),
                writerFactory, aConfiguration().build());
        assertThat(writerFactory.requestsFor(Result.LICENSE)).as("Only one request for LICENSE writer").isEqualTo(1);
        verifyThatResourceNameIsNotWritten();
    }
}
