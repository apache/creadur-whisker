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

class TestLicenseGenerationSourceURLs {

    StringResultWriterFactory writerFactory;
    LoggingVelocityEngine subject;
    DescriptorBuilderForTesting builder;
    Descriptor work;

    @BeforeEach
    void setUp() {
        writerFactory = new StringResultWriterFactory();
        subject = new LoggingVelocityEngine();
        builder = new DescriptorBuilderForTesting().withSourceURL();
        work = builder.withPrimaryLicenseAndThirdPartyOrgInDirectory(".").build();
    }

    @Test
    void noSourceUrlsConfiguration() throws Exception {
        subject.generate(work, writerFactory, aConfiguration().noSourceURLsInLicense().build());
        assertThat(writerFactory.firstOutputFor(Result.LICENSE))
            .as("Expect no source URL when configured without source URLs")
            .doesNotContain(builder.sourceUrl);
    }

    @Test
    void withSourceUrlsConfiguration() throws Exception {
        subject.generate(work, writerFactory, aConfiguration().withSourceURLsInLicense().build());

        assertThat(writerFactory.firstOutputFor(Result.LICENSE))
            .as("Expect source URL when third party contents present")
            .contains(builder.sourceUrl);
    }
}
