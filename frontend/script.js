
const bookingForm = document.getElementById("bookingForm");
const bookingMessage = document.getElementById("bookingMessage");
const movieSelect = document.getElementById("movie");
const movieGrid = document.getElementById("movieGrid");
const seatGrid = document.getElementById("seatGrid");
const seatMessage = document.getElementById("seatMessage");

let selectedSeats = [];
let currentSeats = [];

// Select a movie from its movie card
function selectMovie(movieId) {
    movieSelect.value = String(movieId);

    loadSeats();

    document.getElementById("booking").scrollIntoView({
        behavior: "smooth"
    });
}

// Display movie cards using data from MySQL
function renderMovieCards(movies) {
    movieGrid.replaceChildren();

    if (movies.length === 0) {
        movieGrid.textContent = "No movies available.";
        return;
    }

    const posterClasses = ["poster-one", "poster-two", "poster-three"];

    movies.forEach((movie, index) => {
        const card = document.createElement("article");
        card.className = "movie-card";

        const poster = document.createElement("div");
        poster.className =
            `movie-poster ${posterClasses[index % posterClasses.length]}`;

        const genre = document.createElement("span");
        genre.textContent = movie.genre || "MOVIE";

        const posterTitle = document.createElement("h3");
        posterTitle.textContent = movie.title;

        poster.append(genre, posterTitle);

        const info = document.createElement("div");
        info.className = "movie-info";

        const title = document.createElement("h3");
        title.textContent = movie.title;

        const details = document.createElement("p");
        details.textContent =
            `${movie.genre} · ₹${movie.ticket_price} · ` +
            `${movie.available_seats} seats available`;

        const button = document.createElement("button");
        button.className = "book-button";
        button.textContent = "Book Tickets";

        button.addEventListener("click", () => {
            selectMovie(movie.movie_id);
        });

        info.append(title, details, button);
        card.append(poster, info);

        movieGrid.appendChild(card);
    });
}

// Load movies from the database
async function loadMovies() {
    try {
        const response = await fetch("/api/movies");

        if (!response.ok) {
            throw new Error("Could not load movies");
        }

        const movies = await response.json();

        movieSelect.replaceChildren(
            new Option("Choose a movie", "")
        );

        movies.forEach(movie => {
            movieSelect.add(new Option(
                `${movie.title} — ₹${movie.ticket_price} ` +
                `(${movie.available_seats} seats available)`,
                movie.movie_id
            ));
        });

        renderMovieCards(movies);

    } catch (error) {
        bookingMessage.textContent = error.message;
        movieGrid.textContent = "Could not load movies.";
    }
}

// Load seats for the selected movie
async function loadSeats() {
    selectedSeats = [];
    updateSummary();

    const movieId = movieSelect.value;

    if (!movieId) {
        seatGrid.textContent = "Select a movie to load its seats.";
        return;
    }

    seatGrid.textContent = "Loading seats...";
    seatMessage.textContent = "";

    try {
        const response = await fetch(
            `/api/seats?movieId=${encodeURIComponent(movieId)}`
        );

        if (!response.ok) {
            throw new Error("Could not load seats");
        }

        currentSeats = await response.json();
        renderSeats();

    } catch (error) {
        seatGrid.textContent = error.message;
    }
}

// Display the seat layout
function renderSeats() {
    seatGrid.replaceChildren();

    if (!currentSeats.length) {
        seatGrid.textContent = "No seats found for this movie.";
        return;
    }

    currentSeats.forEach(seat => {
        const button = document.createElement("button");

        button.type = "button";
        button.className = "seat";

        const isBooked = seat.seat_status === "Booked";
        const isSelected = selectedSeats.includes(seat.seat_number);

        button.textContent = seat.seat_number;

        button.classList.add(
            isBooked ? "booked" :
            isSelected ? "selected" : "available"
        );

        button.disabled = isBooked;
        button.title = isBooked ? "Booked" : seat.seat_number;

        button.addEventListener("click", () => {

            if (selectedSeats.includes(seat.seat_number)) {
                selectedSeats = selectedSeats.filter(
                    number => number !== seat.seat_number
                );

            } else if (selectedSeats.length < 10) {
                selectedSeats.push(seat.seat_number);

            } else {
                seatMessage.textContent =
                    "You can select a maximum of 10 seats.";
                return;
            }

            seatMessage.textContent = "";

            renderSeats();
            updateSummary();
        });

        seatGrid.appendChild(button);
    });
}

// Update selected seat summary
function updateSummary() {
    document.getElementById("selectedSeats").textContent =
        selectedSeats.length ? selectedSeats.join(", ") : "None";

    document.getElementById("selectedCount").textContent =
        selectedSeats.length;
}

// Reload seats when movie selection changes
movieSelect.addEventListener("change", loadSeats);

// Handle booking form submission
bookingForm.addEventListener("submit", async event => {
    event.preventDefault();

    if (!movieSelect.value) {
        bookingMessage.textContent = "Please choose a movie.";
        return;
    }

    if (selectedSeats.length === 0) {
        bookingMessage.textContent =
            "Please select your seats before booking.";

        document.getElementById("seatSelection").scrollIntoView({
            behavior: "smooth"
        });

        return;
    }

    const customerName =
        document.getElementById("customerName").value.trim();

    const phone =
        document.getElementById("phone").value.trim();

    const payment =
        document.getElementById("payment").value;

    const tickets =
        Number(document.getElementById("tickets").value);

    if (
        !customerName ||
        !/^\d{10}$/.test(phone) ||
        !payment
    ) {
        bookingMessage.textContent =
            "Enter your name, valid 10-digit phone number and payment method.";
        return;
    }

    if (tickets !== selectedSeats.length) {
        bookingMessage.textContent =
            "Number of tickets must match the number of selected seats.";
        return;
    }

    const submitButton = bookingForm.querySelector(
        'button[type="submit"]'
    );

    submitButton.disabled = true;
    bookingMessage.textContent = "Saving your booking...";

    try {
        const response = await fetch("/api/bookings", {
            method: "POST",

            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },

            body: new URLSearchParams({
                customerName: customerName,
                phone: phone,
                movieId: movieSelect.value,
                tickets: String(selectedSeats.length),
                seats: selectedSeats.join(","),
                payment: payment
            })
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Booking failed.");
        }

        bookingMessage.textContent =
            `Booking confirmed! Booking ID: ${result.bookingId}. ` +
            `Seats: ${selectedSeats.join(", ")}. ` +
            `Total: ₹${Number(result.total).toFixed(2)}.`;

        selectedSeats = [];

        bookingForm.reset();
        updateSummary();

        await loadMovies();
        await loadSeats();

    } catch (error) {
        bookingMessage.textContent =
            `Booking failed: ${error.message}`;

    } finally {
        submitButton.disabled = false;
    }
});

// Load movies when website opens
loadMovies();
