package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.service.TrackedLink;

public interface UpdateChecker {

    boolean supports(String url);

    boolean hasUpdates(TrackedLink link);
}
