/*
 * Copyright (c) 2019 Christian Kaltepoth
 * Copyright (c) 2019, 2025 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 */
package ee.jakarta.tck.mvc.tests.i18n.standard;

import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecAssertions;
import org.jboss.test.audit.annotations.SpecVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ee.jakarta.tck.mvc.Sections;
import ee.jakarta.tck.mvc.util.Archives;

import java.io.IOException;
import java.net.URL;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class I18nStandardTest {

    @ArquillianResource
    private URL baseUrl;

    private WebClient webClient;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(I18nStandardController.class)
                .addView("i18n/standard/view.jsp")
                .build();
    }


    @BeforeEach
    public void before() {
        webClient = new WebClient();
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        webClient.getOptions().setRedirectEnabled(false);
    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.I18N_DEFAULT_RESOLVER, id = "default-locale-resolver")
    })
    public void singleLocaleInAcceptLanguageHeader() throws IOException {

        WebRequest request = new WebRequest(new URL(baseUrl.toString() + "mvc/i18n/standard"));
        request.setAdditionalHeader("Accept-Language", "es");

        WebResponse response = webClient.getPage(request).getWebResponse();

        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Language = [es]"));

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.I18N_DEFAULT_RESOLVER, id = "default-locale-resolver")
    })
    public void multipleLocalesInAcceptLanguageHeader() throws IOException {

        WebRequest request = new WebRequest(new URL(baseUrl.toString() + "mvc/i18n/standard"));
        request.setAdditionalHeader("Accept-Language", "es;q=0.5,fr;q=0.9");

        WebResponse response = webClient.getPage(request).getWebResponse();

        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Language = [fr]"));

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.I18N_DEFAULT_RESOLVER, id = "default-locale-resolver")
    })
    public void missingAcceptLanguageHeader() throws IOException {

        WebRequest request = new WebRequest(new URL(baseUrl.toString() + "mvc/i18n/standard"));
        request.removeAdditionalHeader("Accept-Language");

        WebResponse response = webClient.getPage(request).getWebResponse();

        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Language = [en]"));

    }

}
