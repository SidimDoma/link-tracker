package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.domain.Link;

public interface UpdateChecker {
    boolean supports(String url);

    boolean hasUpdates(Link link);
}
