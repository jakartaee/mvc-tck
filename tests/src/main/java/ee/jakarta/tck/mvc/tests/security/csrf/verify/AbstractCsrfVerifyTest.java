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
package ee.jakarta.tck.mvc.tests.security.csrf.verify;

import org.htmlunit.Page;
import org.htmlunit.WebClient;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlPage;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.net.URL;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;

abstract class AbstractCsrfVerifyTest {

    private WebClient webClient;

    @ArquillianResource
    private URL baseUrl;

    @BeforeEach
    public void before() {
        webClient = new WebClient();
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        webClient.getOptions().setRedirectEnabled(false);
    }

    Page submitForm(String formType, boolean submitValidToken, String name) throws IOException {

        // load page containing the form
        HtmlPage formPage = webClient.getPage(baseUrl.toString() + "mvc/csrf/verify/form");
        assertThat(formPage.getWebResponse().getStatusCode(), equalTo(200));

        // fill name input
        String nameInputId = "input-" + formType;
        DomElement nameInputElement = formPage.getElementById(nameInputId);
        assertNotNull(nameInputElement, "Name input element not found");
        nameInputElement.setAttribute("value", name);

        // change CSRF token if the test verifies invalid token usage
        if (!submitValidToken) {
            String tokenInputId = "token-" + formType;
            DomElement tokenInputElement = formPage.getElementById(tokenInputId);
            assertNotNull(tokenInputElement, "Token input element not found");
            tokenInputElement.setAttribute("value", "INVALID-TOKEN");
        }

        // submit form
        String submitButtonId = "submit-" + formType;
        DomElement submitButton = formPage.getElementById(submitButtonId);
        assertNotNull(submitButton, "Submit button not found");
        return submitButton.click();


    }

}
