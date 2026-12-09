/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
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
package ee.jakarta.tck.mvc.tests.application.asset;

import ee.jakarta.tck.mvc.Sections;
import ee.jakarta.tck.mvc.util.Archives;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.htmlunit.html.HtmlPage;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecAssertions;
import org.jboss.test.audit.annotations.SpecVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Static assets are served from the default asset folder at the URIs returned by {@code MvcContext.asset(String)}.
 */
@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class AssetTest {

    static final String STYLE = "body { color: #123456; }";
    static final String SCRIPT = "console.log('nested');";
    static final String TEXT = "A file name with a space";
    static final String SECRET = "TCK-SECRET-NOT-AN-ASSET";

    /**
     * A PNG image of 1x1 pixels.
     */
    static final byte[] PNG = {
            (byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a, 0x00, 0x00,
            0x00, 0x0d, 0x49, 0x48, 0x44, 0x52, 0x00, 0x00, 0x00, 0x01,
            0x00, 0x00, 0x00, 0x01, 0x08, 0x06, 0x00, 0x00, 0x00, 0x1f,
            0x15, (byte) 0xc4, (byte) 0x89, 0x00, 0x00, 0x00, 0x0d, 0x49, 0x44, 0x41,
            0x54, 0x78, (byte) 0x9c, 0x63, 0x10, 0x32, 0x09, (byte) 0xfb, 0x0f, 0x00,
            0x02, (byte) 0x94, 0x01, (byte) 0x9c, 0x1d, 0x5b, 0x46, 0x5f, 0x00, 0x00,
            0x00, 0x00, 0x49, 0x45, 0x4e, 0x44, (byte) 0xae, 0x42, 0x60, (byte) 0x82
    };

    @ArquillianResource
    private URL baseUrl;

    private WebClient webClient;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(AssetController.class)
                .addView("asset/links.jsp")
                .build()
                .addAsWebInfResource(new StringAsset(STYLE), "assets/css/style.css")
                .addAsWebInfResource(new ByteArrayAsset(PNG), "assets/img/logo.png")
                .addAsWebInfResource(new StringAsset(SCRIPT), "assets/js/lib/deep/script.js")
                .addAsWebInfResource(new StringAsset(TEXT), "assets/docs/read me.txt")
                .addAsWebInfResource(new StringAsset(SECRET), "tck-secret.txt")
                .addAsWebInfResource(new StringAsset(SECRET), "views/asset/tck-secret.txt");
    }

    @BeforeEach
    public void before() {
        webClient = new WebClient();
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        webClient.getOptions().setRedirectEnabled(false);
    }

    /**
     * The URI of an asset includes the context and application paths, and a leading slash is ignored.
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_MVC_CONTEXT, id = "el-access"),
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-uri")
    })
    public void assetUriIncludesBasePath() throws IOException {

        HtmlPage page = links();
        String basePath = page.getElementById("basePath").getTextContent();

        assertThat(href(page, "style"), startsWith(basePath + "/"));
        assertThat(href(page, "leadingSlash"), equalTo(href(page, "style")));

    }

    /**
     * An asset in the default asset folder is served at its URI.
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-folder"),
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-uri"),
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-get")
    })
    public void assetIsServed() throws IOException {

        WebResponse response = get(href(links(), "style"));

        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), equalTo(STYLE));

    }

    /**
     * Assets in nested folders are served.
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-uri"),
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-get")
    })
    public void nestedAssetIsServed() throws IOException {

        WebResponse response = get(href(links(), "nested"));

        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), equalTo(SCRIPT));

    }

    /**
     * Characters that are not allowed in a URI path are encoded, and the asset is served at the URI.
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-uri"),
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-get")
    })
    public void assetWithEncodedNameIsServed() throws IOException {

        String href = href(links(), "space");
        assertThat(href, not(containsString(" ")));

        WebResponse response = get(href);

        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), equalTo(TEXT));

    }

    /**
     * The content type of an asset corresponds to its file name extension, and binary content is served unchanged.
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-get"),
            @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-content-type")
    })
    public void assetHasContentType() throws IOException {

        HtmlPage page = links();

        WebResponse style = get(href(page, "style"));
        assertThat(style.getContentType(), equalTo("text/css"));

        WebResponse logo = get(href(page, "logo"));
        assertThat(logo.getStatusCode(), equalTo(200));
        assertThat(logo.getContentType(), equalTo("image/png"));
        try (InputStream content = logo.getContentAsStream()) {
            assertArrayEquals(PNG, content.readAllBytes());
        }

    }

    /**
     * A request for an asset that doesn't exist fails with 404.
     */
    @Test
    @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-not-found")
    public void missingAssetIsNotFound() throws IOException {

        assertThat(get(href(links(), "missing")).getStatusCode(), equalTo(404));

    }

    /**
     * A request for a folder in the asset folder fails with 404.
     */
    @Test
    @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-not-found")
    public void folderIsNotFound() throws IOException {

        assertThat(get(href(links(), "folder")).getStatusCode(), equalTo(404));

    }

    /**
     * Requests that try to leave the asset folder with encoded parent folder segments don't reach other
     * resources of the archive.
     */
    @Test
    @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-confined")
    public void resourcesOutsideAssetFolderAreNotServed() throws IOException {

        String style = href(links(), "style");
        String assetBase = style.substring(0, style.length() - "css/style.css".length());

        List<String> paths = List.of(
                "%2e%2e/tck-secret.txt",
                "%2E%2E/tck-secret.txt",
                "..%2ftck-secret.txt",
                "%2e%2e%2ftck-secret.txt",
                "css/%2e%2e/%2e%2e/tck-secret.txt",
                "%2e%2e/views/asset/tck-secret.txt",
                "..%5ctck-secret.txt"
        );

        for (String path : paths) {
            WebResponse response = get(assetBase + path);
            assertTrue(response.getStatusCode() < 200 || response.getStatusCode() >= 300,
                    path + " returned " + response.getStatusCode());
            assertThat(path, response.getContentAsString(), not(containsString(SECRET)));
        }

    }

    private HtmlPage links() throws IOException {
        return webClient.getPage(baseUrl.toString() + "mvc/asset");
    }

    static String href(HtmlPage page, String id) {
        return page.getElementById(id).getAttribute("href");
    }

    private WebResponse get(String href) throws IOException {
        return webClient.loadWebResponse(new WebRequest(new URL(baseUrl, href)));
    }

}
