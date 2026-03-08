package backend.academy.linktracker.bot.service;

import java.net.URI;
import java.net.URISyntaxException;

public class LinkValidator {

    public static boolean isValidLink(String url) {
        try {
            URI uri = new URI(url);

            if (uri.getScheme() == null || uri.getHost() == null) {
                return false;
            }
            if (!uri.getScheme().equals("http") && !uri.getScheme().equals("https")) {
                return false;
            }

            String host = uri.getHost().toLowerCase();
            if (!host.contains("github.com") && !host.contains("stackoverflow.com")) {
                return false;
            }

            return true;

        } catch (URISyntaxException e) {
            return false;
        }
    }
}
