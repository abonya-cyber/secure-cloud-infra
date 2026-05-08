package kz.narxoz.securecloud.controller;

import kz.narxoz.securecloud.service.S3FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequiredArgsConstructor
public class FilesController {

    private final S3FileService s3FileService;

    @GetMapping("/files")
    @PreAuthorize("hasAnyRole('VIEWER', 'EDITOR', 'ADMIN')")
    public String files(Model model) {
        model.addAttribute("files", s3FileService.listFiles());
        return "files";
    }

    @GetMapping("/files/upload")
    @PreAuthorize("hasAnyRole('EDITOR', 'ADMIN')")
    public String uploadPage() {
        return "upload";
    }

    @PostMapping("/files/upload")
    @PreAuthorize("hasAnyRole('EDITOR', 'ADMIN')")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        if (!file.isEmpty()) {
            s3FileService.uploadFile(file);
        }

        return "redirect:/files";
    }
}