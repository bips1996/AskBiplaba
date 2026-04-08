package com.askbiplaba.service.impl;

import com.askbiplaba.dto.response.PortfolioResponse;
import com.askbiplaba.exception.PortfolioFetchException;
import com.askbiplaba.service.PortfolioService;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class PortfolioServiceImpl implements PortfolioService {

    @Value("${PORTFOLIO_URL:https://www.biplaba.me}")
    private String defaultPortfolioUrl;

    private static final int TIMEOUT_MILLISECONDS = 10000;

    @Override
    public PortfolioResponse fetchPortfolio() {
        return fetchPortfolio(defaultPortfolioUrl);
    }

    @Override
    public PortfolioResponse fetchPortfolio(String url) {
        log.info("Fetching portfolio data from: {}", url);
        
        try {
            Document doc = Jsoup.connect(url)
                    .timeout(TIMEOUT_MILLISECONDS)
                    .userAgent("Mozilla/5.0 (compatible; AskBiplaba/1.0)")
                    .get();
            
            return parsePortfolioData(doc);
            
        } catch (IOException e) {
            log.error("Failed to fetch portfolio from: {}", url, e);
            throw new PortfolioFetchException("Failed to fetch portfolio data: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error parsing portfolio data", e);
            throw new PortfolioFetchException("Failed to parse portfolio data: " + e.getMessage(), e);
        }
    }

    private PortfolioResponse parsePortfolioData(Document doc) {
        log.debug("Parsing portfolio HTML document");
        
        // Extract basic information
        String name = extractName(doc);
        String title = extractTitle(doc);
        String about = extractAbout(doc);
        String yearsOfExperience = extractYearsOfExperience(doc);
        String projectsCount = extractProjectsCount(doc);
        String email = extractEmail(doc);
        
        // Extract projects
        List<PortfolioResponse.Project> projects = extractProjects(doc);
        
        // Extract skills
        PortfolioResponse.SkillSet skills = extractSkills(doc);
        
        // Extract social links
        List<String> socialLinks = extractSocialLinks(doc);
        
        log.info("Successfully parsed portfolio for: {}", name);
        log.debug("Found {} projects, {} skills in total", 
                projects.size(), 
                skills.languages().size() + skills.frameworks().size() + 
                skills.infrastructure().size() + skills.databases().size());
        
        return new PortfolioResponse(
                name, title, about, yearsOfExperience, projectsCount, 
                email, projects, skills, socialLinks
        );
    }

    private String extractName(Document doc) {
        // Look for name in header or profile section
        Element nameElement = doc.selectFirst("h1:contains(BIPLABA), .name, #name");
        if (nameElement != null) {
            return nameElement.text().trim();
        }
        
        // Fallback: Extract from meta tags or title
        Element metaAuthor = doc.selectFirst("meta[name=author]");
        if (metaAuthor != null) {
            return metaAuthor.attr("content");
        }
        
        return "Biplaba Samantaray"; // Default from the page
    }

    private String extractTitle(Document doc) {
        Element titleElement = doc.selectFirst("h2:contains(Software Engineer), .title, .role");
        return titleElement != null ? titleElement.text().trim() : "Software Engineer";
    }

    private String extractAbout(Document doc) {
        // Look for about section
        Element aboutSection = doc.selectFirst("#about, .about-section");
        if (aboutSection != null) {
            Element description = aboutSection.selectFirst("p");
            if (description != null) {
                return description.text().trim();
            }
        }
        
        // Fallback to any paragraph containing profile info
        Elements paragraphs = doc.select("p:contains(software engineer), p:contains(passion)");
        if (!paragraphs.isEmpty()) {
            return paragraphs.first().text().trim();
        }
        
        return "Software engineer passionate about building impactful solutions";
    }

    private String extractYearsOfExperience(Document doc) {
        // Look for text like "4+ Years"
        String docText = doc.text();
        Pattern pattern = Pattern.compile("(\\d+)\\+?\\s*Years?", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(docText);
        if (matcher.find()) {
            return matcher.group(1) + "+";
        }
        return "4+";
    }

    private String extractProjectsCount(Document doc) {
        // Look for text like "15+ Projects"
        String docText = doc.text();
        Pattern pattern = Pattern.compile("(\\d+)\\+?\\s*Projects?", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(docText);
        if (matcher.find()) {
            return matcher.group(1) + "+";
        }
        return "15+";
    }

    private String extractEmail(Document doc) {
        // Look for mailto links
        Element emailLink = doc.selectFirst("a[href^=mailto:]");
        if (emailLink != null) {
            String href = emailLink.attr("href");
            return href.replace("mailto:", "").split("\\?")[0];
        }
        return "samantaraybiplaba@gmail.com"; // Default from the page
    }

    private List<PortfolioResponse.Project> extractProjects(Document doc) {
        List<PortfolioResponse.Project> projects = new ArrayList<>();
        
        // Look for portfolio section
        Element portfolioSection = doc.selectFirst("#projects, .portfolio, #portfolio");
        if (portfolioSection == null) {
            portfolioSection = doc;
        }
        
        // Find project cards or sections (look for project names we know exist)
        Elements projectElements = portfolioSection.select("h3, h2");
        
        for (Element projectTitle : projectElements) {
            String title = projectTitle.text().trim();
            
            // Skip if it's a section header
            if (title.matches("(?i)(portfolio|my skills|about|languages|frameworks|infrastructure|dbms|find me).*")) {
                continue;
            }
            
            // Get description from next sibling or parent section
            String description = "";
            List<String> technologies = new ArrayList<>();
            
            Element parent = projectTitle.parent();
            if (parent != null) {
                Element descElement = parent.selectFirst("p");
                if (descElement != null) {
                    description = descElement.text().trim();
                }
                
                // Extract technologies (look for tags, badges, or tech names)
                Elements techElements = parent.select(".tech, .technology, [class*=badge]");
                for (Element tech : techElements) {
                    String techName = tech.text().trim();
                    if (!techName.isEmpty()) {
                        technologies.add(techName);
                    }
                }
                
                // If no tech elements found, extract from text
                if (technologies.isEmpty()) {
                    String parentText = parent.text();
                    technologies = extractTechnologiesFromText(parentText);
                }
            }
            
            // Determine category
            String category = determineCategory(title, description);
            
            if (!title.isEmpty() && !description.isEmpty()) {
                projects.add(new PortfolioResponse.Project(title, description, technologies, category));
            }
        }
        
        log.debug("Extracted {} projects", projects.size());
        return projects;
    }

    private List<String> extractTechnologiesFromText(String text) {
        List<String> technologies = new ArrayList<>();
        String[] commonTechs = {
            "Java", "Spring Boot", "Node.js", "Postgres", "Docker", "AWS", "CircleCI",
            "Python", "Pygame", "AI", "Minimax", "Alpha-Beta",
            "JavaScript", "TypeScript", "React", "MongoDB", "GraphQL",
            "C++", "FastAPI", "Gatsby", "PostgreSQL", "SQLite", "GCP", "Linux", "Nginx"
        };
        
        for (String tech : commonTechs) {
            if (text.contains(tech)) {
                technologies.add(tech);
            }
        }
        
        return technologies;
    }

    private String determineCategory(String title, String description) {
        String combined = (title + " " + description).toLowerCase();
        
        if (combined.contains("professional") || combined.contains("backend engineer") || combined.contains("work")) {
            return "Professional";
        } else if (combined.contains("academic") || combined.contains("algorithm") || combined.contains("academics")) {
            return "Academic";
        } else if (combined.contains("server") || combined.contains("tcp") || combined.contains("socket")) {
            return "Server";
        } else if (combined.contains("optimization") || combined.contains("algorithm")) {
            return "Optimized";
        } else if (combined.contains("e-commerce") || combined.contains("graphql")) {
            return "E-commerce";
        }
        
        return "Personal";
    }

    private PortfolioResponse.SkillSet extractSkills(Document doc) {
        List<PortfolioResponse.Skill> languages = extractSkillCategory(doc, "Languages", "Java", "JavaScript", "TypeScript", "Python");
        List<PortfolioResponse.Skill> frameworks = extractSkillCategory(doc, "Frameworks", "Spring Boot", "NodeJS", "FastAPI", "ReactJS", "Gatsby");
        List<PortfolioResponse.Skill> infrastructure = extractSkillCategory(doc, "Infrastructure", "AWS", "GCP", "Docker", "Linux", "Nginx");
        List<PortfolioResponse.Skill> databases = extractSkillCategory(doc, "DBMS", "PostgreSQL", "SQLite", "MongoDB");
        
        return new PortfolioResponse.SkillSet(languages, frameworks, infrastructure, databases);
    }

    private List<PortfolioResponse.Skill> extractSkillCategory(Document doc, String category, String... defaultSkills) {
        List<PortfolioResponse.Skill> skills = new ArrayList<>();
        
        // Try to find skills section by category
        Element categorySection = doc.selectFirst("h2:contains(" + category + "), h3:contains(" + category + ")");
        
        if (categorySection != null) {
            Element parent = categorySection.parent();
            if (parent != null) {
                Elements skillElements = parent.select("img + *"); // Skills with icons
                
                for (Element skillElement : skillElements) {
                    String skillName = skillElement.text().trim();
                    String proficiency = extractProficiency(skillElement, parent);
                    
                    if (!skillName.isEmpty() && !skillName.matches("\\d+%")) {
                        skills.add(new PortfolioResponse.Skill(skillName, proficiency));
                    }
                }
            }
        }
        
        // If no skills found, use defaults with pattern matching from document
        if (skills.isEmpty()) {
            String docText = doc.text();
            for (String skill : defaultSkills) {
                Pattern pattern = Pattern.compile(skill + "\\s*(\\d+)%", Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(docText);
                String proficiency = "N/A";
                if (matcher.find()) {
                    proficiency = matcher.group(1) + "%";
                }
                skills.add(new PortfolioResponse.Skill(skill, proficiency));
            }
        }
        
        log.debug("Extracted {} skills for category: {}", skills.size(), category);
        return skills;
    }

    private String extractProficiency(Element skillElement, Element parent) {
        // Look for percentage in nearby elements
        Element proficiencyElement = skillElement.selectFirst(":contains(%)");
        if (proficiencyElement != null) {
            Pattern pattern = Pattern.compile("(\\d+)%");
            Matcher matcher = pattern.matcher(proficiencyElement.text());
            if (matcher.find()) {
                return matcher.group(1) + "%";
            }
        }
        
        // Check siblings
        Element nextSibling = skillElement.nextElementSibling();
        if (nextSibling != null && nextSibling.text().matches(".*\\d+%.*")) {
            Pattern pattern = Pattern.compile("(\\d+)%");
            Matcher matcher = pattern.matcher(nextSibling.text());
            if (matcher.find()) {
                return matcher.group(1) + "%";
            }
        }
        
        return "N/A";
    }

    private List<String> extractSocialLinks(Document doc) {
        List<String> socialLinks = new ArrayList<>();
        
        // Find social links section
        Elements linkElements = doc.select("a[href*=github.com], a[href*=linkedin.com], " +
                "a[href*=facebook.com], a[href*=instagram.com], a[href*=whatsapp.com]");
        
        for (Element link : linkElements) {
            String href = link.attr("href");
            if (!href.isEmpty() && !socialLinks.contains(href)) {
                socialLinks.add(href);
            }
        }
        
        log.debug("Extracted {} social links", socialLinks.size());
        return socialLinks;
    }
}
