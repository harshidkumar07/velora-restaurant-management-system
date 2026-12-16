package com.velora.backend.controller;

import com.velora.backend.dto.EnquiryRequest;
import com.velora.backend.entity.Enquiry;
import com.velora.backend.enums.EnquiryStatus;
import com.velora.backend.repository.EnquiryRepository;
import com.velora.backend.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/enquiries")
public class EnquiryController {

    private final EnquiryRepository enquiryRepository;
    private final RateLimitService rateLimitService;

    public EnquiryController(
            EnquiryRepository enquiryRepository,
            RateLimitService rateLimitService) {
        this.enquiryRepository = enquiryRepository;
        this.rateLimitService = rateLimitService;
    }

    @GetMapping
    public List<Enquiry> getEnquiries() {
        return enquiryRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Enquiry createEnquiry(
            @Valid @RequestBody EnquiryRequest request,
            HttpServletRequest httpRequest) {

        // Reject automated submissions caught by the honeypot.
        if (request.getWebsite() != null &&
                !request.getWebsite().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to process enquiry");
        }

        // Limit contact form attempts per IP address.
        rateLimitService.checkLimit("enquiry", httpRequest);

        Enquiry enquiry = new Enquiry();

        enquiry.setCustomerName(request.getCustomerName());
        enquiry.setEmail(request.getEmail());
        enquiry.setPhone(request.getPhone());
        enquiry.setSubject(request.getSubject());
        enquiry.setMessage(request.getMessage());

        enquiry.setStatus(EnquiryStatus.NEW.name());

        return enquiryRepository.save(enquiry);
    }

    @PutMapping("/{id}/status")
    public Enquiry updateStatus(
            @PathVariable Long id,
            @RequestBody EnquiryStatus status) {

        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Enquiry not found"));

        enquiry.setStatus(status.name());
        return enquiryRepository.save(enquiry);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEnquiry(@PathVariable Long id) {

        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Enquiry not found"));

        enquiryRepository.delete(enquiry);
    }
}
