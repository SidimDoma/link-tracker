package backend.academy.linktracker.scrapper.updateChecker;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UpdateCheckerRegistry {

    private final List<UpdateChecker> checkers;

    public UpdateChecker getChecker(String url) {
        return checkers.stream()
                .filter(c -> c.supports(url))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported URL: " + url));
    }
}
