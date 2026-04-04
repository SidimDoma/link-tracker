package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.UpdateDetail;
import java.util.Optional;

public interface UpdateChecker {
    boolean supports(String url);

    Optional<UpdateDetail> checkUpdates(Link link);
}
