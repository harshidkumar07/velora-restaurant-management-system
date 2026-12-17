const reservationForm = document.getElementById("reservation-form");
const reservationMessage = document.getElementById("reservation-message");
const submitButton = reservationForm.querySelector('button[type="submit"]');

const dateInput = document.getElementById("reservationDate");
const timeInput = document.getElementById("reservationTime");

function getLocalDate() {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");

  return `${year}-${month}-${day}`;
}

dateInput.min = getLocalDate();

function validateReservationDateTime() {
  const date = dateInput.value;
  const time = timeInput.value;

  if (!date || !time) {
    return "Please select a reservation date and time.";
  }

  const now = new Date();
  const localToday = getLocalDate();

  if (date < localToday) {
    return "Reservations cannot be made for past dates.";
  }

  if (date === localToday) {
    const [hours, minutes] = time.split(":").map(Number);
    const reservationTime = new Date(now);
    reservationTime.setHours(hours, minutes, 0, 0);

    if (reservationTime <= now) {
      return "Reservations cannot be made for past times.";
    }
  }

  const [hours] = time.split(":").map(Number);
  const validLunch = hours >= 11 && hours <= 13;
  const validDinner = hours >= 19 && hours <= 21;

  if (!validLunch && !validDinner) {
    return "Reservations can start from 11 AM to 1 PM or 7 PM to 9 PM.";
  }

  return "";
}

reservationForm.addEventListener("submit", async (event) => {
  event.preventDefault();

  const validationMessage = validateReservationDateTime();
  if (validationMessage) {
    reservationMessage.textContent = validationMessage;
    return;
  }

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
  } finally {
    submitButton.disabled = false;
    submitButton.textContent = "Request Reservation";
  }
});
