package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.TrackedLink;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
@RequiredArgsConstructor
public class LinkController {

    private final LinkService linkService;

    @PostMapping
    public void addLink(@RequestBody AddLinkRequest request) {
        linkService.addLink(request.chatId(), request.url(), request.tags());
    }

    @DeleteMapping
    public void removeLink(@RequestBody RemoveLinkRequest request) {
        linkService.removeLink(request.chatId(), request.url());
    }

    @GetMapping
    public List<TrackedLink> getLinks(@RequestParam("chatId") long chatId) {
        return linkService.getLinks(chatId);
    }
}
