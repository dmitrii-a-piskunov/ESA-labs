package org.example.tasktracker.api;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

@Component
public class XmlStylesheetFilter extends OncePerRequestFilter {
    private static final String XML_DECLARATION = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n";
    private static final String XSL_PI = "<?xml-stylesheet type=\"text/xsl\" href=\"/xsl/task-tracker.xsl\"?>\n";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(request, wrappedResponse);

        String contentType = wrappedResponse.getContentType();
        byte[] body = wrappedResponse.getContentAsByteArray();

        if (contentType != null && contentType.contains("xml") && body.length > 0) {
            String xml = new String(body, StandardCharsets.UTF_8);
            String withStylesheet = addStylesheet(xml);
            byte[] updatedBytes = withStylesheet.getBytes(StandardCharsets.UTF_8);

            response.setContentLength(updatedBytes.length);
            response.getOutputStream().write(updatedBytes);
            return;
        }

        wrappedResponse.copyBodyToResponse();
    }

    private String addStylesheet(String xml) {
        if (xml.startsWith("<?xml ")) {
            int declarationEnd = xml.indexOf("?>");
            if (declarationEnd >= 0) {
                int insertPos = declarationEnd + 2;
                return xml.substring(0, insertPos) + "\n" + XSL_PI + xml.substring(insertPos).stripLeading();
            }
        }
        return XML_DECLARATION + XSL_PI + xml;
    }
}
