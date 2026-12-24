package br.com.horizonte.contact.dto;

import br.com.horizonte.contact.model.Contact;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank(message = "Please enter your first name.")
        @Size(max = 100, message = "First name must have at most 100 characters.")
        String firstName,

        @NotBlank(message = "Please enter your last name.")
        @Size(max = 100, message = "Last name must have at most 100 characters.")
        String lastName,

        @NotBlank(message = "Please enter a valid email address.")
        @Email(message = "Please enter a valid email address.")
        @Size(max = 254, message = "Email must have at most 254 characters.")
        String email,

        // Optional: accepts null, empty or the form's mask format
        @Pattern(regexp = "|\\(\\d{2}\\) \\d{4,5}-\\d{4}", message = "Please enter the phone number as (00) 00000-0000.")
        String phone,

        @NotNull(message = "Please select a role.")
        @Pattern(regexp = "prospective-student|current-student|parent-guardian|alumnus", message = "Please select a valid role.")
        String role,

        @NotNull(message = "Please select a department.")
        @Pattern(regexp = "admissions|tuition|registrar|internships-careers|it-support|other", message = "Please select a valid department.")
        String department,

        @NotBlank(message = "Please enter a subject.")
        @Size(max = 100, message = "Subject must have at most 100 characters.")
        String subject,

        @NotBlank(message = "Message must have between 20 and 1000 characters.")
        @Size(min = 20, max = 1000, message = "Message must have between 20 and 1000 characters.")
        String message,

        @NotNull(message = "You must authorize us to contact you.")
        @AssertTrue(message = "You must authorize us to contact you.")
        Boolean consent) {

    public Contact toEntity() {
        String providedPhone = phone == null || phone.isEmpty() ? null : phone;
        return new Contact(firstName, lastName, email, providedPhone, role, department, subject, message, consent);
    }
}
