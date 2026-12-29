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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.apache.commons.cli.AlreadySelectedException;
import org.apache.commons.cli.ParseException;
import org.apache.creadur.whisker.app.Act;
import org.apache.creadur.whisker.app.StreamableResource;
import org.apache.creadur.whisker.app.Whisker;
import org.apache.creadur.whisker.app.load.StreamableClassPathResource;
import org.apache.creadur.whisker.app.load.StreamableFileNameResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TestCommandParsing {

    private static final String LONG_OPT = "--";
    private static final String SHORT_OPT = "-";
    private Main subject;

    @BeforeEach
    void setUp() {
        subject = new Main(new Whisker());
    }

    @ParameterizedTest
    @CsvSource({
        "ACT_TO_AUDIT, ACT_TO_GENERATE",
        "ACT_TO_SKELETON, ACT_TO_GENERATE",
        "ACT_TO_AUDIT, ACT_TO_SKELETON"
    })
    void actsAreMutuallyExclusive(final CommandLineOption act, final CommandLineOption otherAct) {
        final String[] args = args(longOpt(CommandLineOption.LICENSE_DESCRIPTION.getLongName()), "PATH",
                longOpt(act.getLongName()),
                longOpt(otherAct.getLongName()));

        assertThatExceptionOfType(AlreadySelectedException.class)
            .as("Expected %s together with %s to throw exception", act, otherAct)
            .isThrownBy(() -> subject.configure(args));
    }

    @Test
    void setGenerateAct() throws ParseException {
        checkSetActForOption(Act.GENERATE, CommandLineOption.ACT_TO_GENERATE);
    }

    @Test
    void setAuditAct() throws ParseException {
        checkSetActForOption(Act.AUDIT, CommandLineOption.ACT_TO_AUDIT);
    }

    @Test
    void setSkeletonAct() throws ParseException {
        checkSetActForOption(Act.SKELETON, CommandLineOption.ACT_TO_SKELETON);
    }

    /**
     * @param act
     * @param option
     * @throws ParseException
     */
    private void checkSetActForOption(Act act, CommandLineOption option)
            throws ParseException {
        checkSetActForArg(act, longOpt(option.getLongName()));
        checkSetActForArg(act, shortOpt(option.getShortName()));
    }

    private void checkSetActForArg(Act act, String actArg) throws ParseException {
        final String[] args = args(longOpt(CommandLineOption.LICENSE_DESCRIPTION.getLongName()), "PATH",
                shortOpt(CommandLineOption.SOURCE.getShortName()), "path", actArg);

        assertThat(subject.configure(args).getAct())
            .as("%s arg should set property on Whisker", actArg)
            .isEqualTo(act);
    }

    @Test
    void setSourceByCli() throws ParseException {
        checkSourceWithPath("/some/path");
        checkSourceWithPath("/");
        checkSourceWithPath("relative");
    }

    @Test
    void auditRequiresSource() {
        final String[] args = args(
                longOpt(CommandLineOption.ACT_TO_AUDIT.getLongName()),
                shortOpt(CommandLineOption.LICENSE_DESCRIPTION.getShortName()), "some/path");

        assertThatExceptionOfType(ParseException.class)
            .as("Audit requires source")
            .isThrownBy(() -> subject.configure(args));
    }

    /**
     * @param aPath
     */
    private void checkSourceWithPath(String aPath) throws ParseException {
        checkSource(aPath, shortOpt(CommandLineOption.SOURCE.getShortName()));
        checkSource(aPath, longOpt(CommandLineOption.SOURCE.getLongName()));
    }

    private void checkSource(String aPath, String arg) throws ParseException {
        assertThat(subject.configure(args(arg, aPath,
                longOpt(CommandLineOption.ACT_TO_AUDIT.getLongName()),
                shortOpt(CommandLineOption.LICENSE_DESCRIPTION.getShortName()), "Whatever/bin")).getSource())
            .as("Source arg should set property on Whisker")
            .isEqualTo(aPath);
    }

    @Test
    void setLicenseDescriptorShortByCLI() throws ParseException {
        exerciseShortLicenseDescriptionWithPath("/some/path");
        exerciseShortLicenseDescriptionWithPath("another/path");
        exerciseShortLicenseDescriptionWithPath("short");
        exerciseShortLicenseDescriptionWithPath("");
        exerciseShortLicenseDescriptionWithPath("http://url.style/path");
    }

    @Test
    void setLicenseDescriptorLongByCLI() throws ParseException {
        exerciseLongLicenseDescriptionWithPath("/some/path");
        exerciseLongLicenseDescriptionWithPath("another/path");
        exerciseLongLicenseDescriptionWithPath("short");
        exerciseLongLicenseDescriptionWithPath("");
        exerciseLongLicenseDescriptionWithPath("http://url.style/path");
    }

    /**
     * @param aPath
     */
    private void exerciseShortLicenseDescriptionWithPath(String aPath) throws ParseException {
        exerciseLicenseDescriptor(aPath, shortOpt(CommandLineOption.LICENSE_DESCRIPTION.getShortName()));
    }

    /**
     * @param licenseDescriptorShortOpt
     * @return
     */
    private String shortOpt(char licenseDescriptorShortOpt) {
        return SHORT_OPT + licenseDescriptorShortOpt;
    }

    /**
     * @param aPath
     */
    private void exerciseLongLicenseDescriptionWithPath(String aPath) throws ParseException {
        exerciseLicenseDescriptor(aPath, longOpt(CommandLineOption.LICENSE_DESCRIPTION.getLongName()));
    }

    /**
     * @param licenseDescriptorLongOpt
     * @return
     */
    private String longOpt(String licenseDescriptorLongOpt) {
        return LONG_OPT + licenseDescriptorLongOpt;
    }

    /**
     * @param aPath
     * @param arg
     * @throws ParseException
     */
    private void exerciseLicenseDescriptor(String aPath, String arg)
            throws ParseException {
        final StreamableResource streamableResource = subject.configure(
                        args(arg, aPath, longOpt(CommandLineOption.ACT_TO_GENERATE.getLongName())))
                            .getLicenseDescriptor();

        assertThat(name(streamableResource))
            .as("License descriptor arg should set property on Whisker")
            .isEqualTo(aPath);
    }

    private String name(final StreamableResource streamableResource) {
        if (streamableResource instanceof StreamableClassPathResource) {
            return ((StreamableClassPathResource)streamableResource).getName();
        } else {
            return ((StreamableFileNameResource)streamableResource).getFileName();
        }
    }

    private String[] args(String ...strings) {
        return strings;
    }
}
