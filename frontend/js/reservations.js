const reservationForm = document.getElementById("reservation-form");
const reservationMessage = document.getElementById("reservation-message");
const submitButton = reservationForm.querySelector('button[type="submit"]');

const dateInput = document.getElementById("reservationDate");

function getLocalDate() {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");

  return `${year}-${month}-${day}`;
}

dateInput.min = getLocalDate();

reservationForm.addEventListener("submit", async (event) => {
  event.preventDefault();

  reservationMessage.textContent = "";
  submitButton.disabled = true;
  submitButton.textContent = "Submitting...";

  const reservation = {
    customerName: document.getElementById("customerName").value.trim(),
    email: document.getElementById("email").value.trim(),
    phone: document.getElementById("phone").value.trim(),
    reservationDate: dateInput.value,
    reservationTime: document.getElementById("reservationTime").value,
    guests: Number(document.getElementById("guests").value),
    specialRequest: document.getElementById("specialRequest").value.trim(),
    website: document.getElementById("website").value.trim(),
  };

  try {
    const response = await apiRequest("/reservations", {
      method: "POST",
      body: JSON.stringify(reservation),
    });

    console.log("Reservation response:", response);

    if (response?.bookingReference) {
      reservationMessage.textContent =
        `Your reservation request has been submitted successfully. ` +
        `Your booking reference is ${response.bookingReference}. ` +
        "Please keep it for future reference.";
    } else {
      reservationMessage.textContent =
        "Your reservation request has been submitted successfully.";
    }

    reservationForm.reset();
    dateInput.min = getLocalDate();
    document.getElementById("guests").value = 2;
  } catch (error) {
    reservationMessage.textContent =
      error.message || "Unable to submit your reservation. Please try again.";

    console.error("Reservation submission error:", error);
  } finally {
    submitButton.disabled = false;
    submitButton.textContent = "Request Reservation";
  }
});
