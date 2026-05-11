package com.askbiplaba.service;

import com.askbiplaba.config.DataSyncProperties;
import com.askbiplaba.integration.drive.GoogleDriveBinaryDownloader;
import com.askbiplaba.integration.drive.PdfTextExtractor;
import com.askbiplaba.integration.github.GitHubKnowledgeFetcher;
import com.askbiplaba.integration.portfolio.PortfolioSiteFetcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class DataSyncService {

    private static final Logger log = LoggerFactory.getLogger(DataSyncService.class);

    public static final String FILE_RESUME = "resume.md";
    public static final String FILE_GITHUB = "github.md";
    public static final String FILE_PORTFOLIO = "portfolio.md";

    private final DataSyncProperties props;
    private final GoogleDriveBinaryDownloader driveDownloader;
    private final PdfTextExtractor pdfTextExtractor;
    private final GitHubKnowledgeFetcher gitHubKnowledgeFetcher;
    private final PortfolioSiteFetcher portfolioSiteFetcher;

    public DataSyncService(DataSyncProperties props,
                           GoogleDriveBinaryDownloader driveDownloader,
                           PdfTextExtractor pdfTextExtractor,
                           GitHubKnowledgeFetcher gitHubKnowledgeFetcher,
                           PortfolioSiteFetcher portfolioSiteFetcher) {
        this.props = props;
        this.driveDownloader = driveDownloader;
        this.pdfTextExtractor = pdfTextExtractor;
        this.gitHubKnowledgeFetcher = gitHubKnowledgeFetcher;
        this.portfolioSiteFetcher = portfolioSiteFetcher;
    }

    public Path knowledgeDir() {
        return Path.of(props.getDirectory()).toAbsolutePath().normalize();
    }

    public SyncResult refreshAll() {
        ensureDir();
        Set<String> written = new LinkedHashSet<>();
        written.add(refreshResume().filename());
        written.add(refreshGitHub().filename());
        written.add(refreshPortfolio().filename());
        return new SyncResult(written.stream().toList(), knowledgeDir().toString());
    }

    public FileWriteResult refreshResume() {
        ensureDir();
        String id = props.getResumeGoogleFileId();
        if (id == null || id.isBlank()) {
            throw new IllegalStateException("datasync.resume-google-file-id is not set");
        }
        byte[] pdf = driveDownloader.downloadByFileId(id);
        String text;
        try {
            text = pdfTextExtractor.extract(pdf);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read PDF text from Drive file", e);
        }
        String md = "# Resume (from Google Drive)\n\n" + text;
        Path out = writeAtomic(FILE_RESUME, md);
        log.info("Wrote resume to {}", out);
        return new FileWriteResult(FILE_RESUME, out.toString());
    }

    public FileWriteResult refreshGitHub() {
        ensureDir();
        String md = gitHubKnowledgeFetcher.fetchAsMarkdown(props);
        Path out = writeAtomic(FILE_GITHUB, md);
        log.info("Wrote GitHub snapshot to {}", out);
        return new FileWriteResult(FILE_GITHUB, out.toString());
    }

    public FileWriteResult refreshPortfolio() {
        ensureDir();
        String text = portfolioSiteFetcher.fetchPlainText(props.getPortfolioUrl(), props);
        Path out = writeAtomic(FILE_PORTFOLIO, text);
        log.info("Wrote portfolio snapshot to {}", out);
        return new FileWriteResult(FILE_PORTFOLIO, out.toString());
    }

    private void ensureDir() {
        try {
            Files.createDirectories(knowledgeDir());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create knowledge directory: " + knowledgeDir(), e);
        }
    }

    private Path writeAtomic(String filename, String content) {
        Path dir = knowledgeDir();
        Path target = dir.resolve(filename);
        Path tmp = dir.resolve("." + filename + ".tmp");
        try {
            Files.writeString(tmp, content, StandardCharsets.UTF_8);
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(tmp);
            } catch (IOException ignored) {
            }
            throw new IllegalStateException("Failed to write " + target, e);
        }
        return target;
    }

    public record FileWriteResult(String filename, String absolutePath) {
    }

    public record SyncResult(java.util.List<String> filesWritten, String directory) {
    }
}
