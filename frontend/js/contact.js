const contactForm = document.getElementById("contact-form");
const contactMessage = document.getElementById("contact-message");
const submitButton = contactForm.querySelector('button[type="submit"]');

contactForm.addEventListener("submit", async (event) => {
  event.preventDefault();

  contactMessage.textContent = "";
  submitButton.disabled = true;
  submitButton.textContent = "Sending...";

  const enquiry = {
    customerName: document.getElementById("customerName").value.trim(),
    email: document.getElementById("email").value.trim(),
    phone: document.getElementById("phone").value.trim(),
    subject: document.getElementById("subject").value.trim(),
    message: document.getElementById("message").value.trim(),
    website: document.getElementById("website").value.trim(),
  };

  try {
    await apiRequest("/enquiries", {
      method: "POST",
      body: JSON.stringify(enquiry),
    });

    contactMessage.textContent =
      "Thank you. Your message has been submitted successfully.";

    contactForm.reset();
  } catch (error) {
    contactMessage.textContent =
      error.message || "Unable to send your message. Please try again.";

    console.error("Enquiry submission error:", error);
  } finally {
    submitButton.disabled = false;
    submitButton.textContent = "Send Message";
  }
});
