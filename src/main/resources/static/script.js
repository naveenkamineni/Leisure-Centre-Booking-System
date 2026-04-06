// Configuration
const API_BASE_URL = 'http://localhost:8080/api';

// Store current booking data
let currentBooking = null;
let currentSchedule = null;
let currentReportData = null;

// Helper function to get day of week from date string (yyyy-MM-dd) without timezone issues
function getDayOfWeekFromDateString(dateStr) {
    const [year, month, day] = dateStr.split('-').map(Number);
    const date = new Date(year, month - 1, day); // month is 0-indexed
    return date.getDay(); // 0=Sunday, 6=Saturday
}

// API Functions
async function apiCall(endpoint, method = 'GET', data = null) {
    try {
        let url = `${API_BASE_URL}${endpoint}`;
        
        const options = {
            method,
            headers: {
                'Content-Type': 'application/json',
                'Cache-Control': 'no-cache, no-store, must-revalidate',
                'Pragma': 'no-cache',
                'Expires': '0'
            }
        };

        if (data) {
            options.body = JSON.stringify(data);
        }
        
        // Add cache-busting parameter for GET requests
        if (method === 'GET') {
            const separator = url.includes('?') ? '&' : '?';
            url += separator + '_t=' + new Date().getTime();
        }

        const response = await fetch(url, options);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || result.message || 'API Error');
        }

        return result;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// Show/Hide Loading Spinner
function showLoading() {
    document.getElementById('loadingSpinner').style.display = 'block';
}

function hideLoading() {
    document.getElementById('loadingSpinner').style.display = 'none';
}

// Toggle Menu
function toggleMenu() {
    const menu = document.getElementById('dropdownMenu');
    menu.classList.toggle('active');
}

// Close menu when clicking outside
document.addEventListener('click', function(event) {
    const menu = document.getElementById('dropdownMenu');
    const menuBtn = document.querySelector('.menu-btn');
    
    if (!menu.contains(event.target) && !menuBtn.contains(event.target)) {
        menu.classList.remove('active');
    }
});

// Handle Menu Clicks
function handleMenuClick(action) {
    const menu = document.getElementById('dropdownMenu');
    menu.classList.remove('active');

    switch(action) {
        case 'availability':
            showAvailability();
            break;
        case 'book':
            showBookingForm();
            break;
        case 'reschedule':
            showRescheduleForm();
            break;
        case 'cancel':
            showCancelForm();
            break;
        case 'rate':
            showRateForm();
            break;
        case 'report':
            showReportForm();
            break;
        case 'search':
            showSearchBookings();
            break;
        case 'exit':
            handleExit();
            break;
    }
}

// Hide All Sections
function hideAllSections() {
    document.getElementById('welcomeSection').style.display = 'none';
    document.getElementById('servicesSection').style.display = 'none';
    document.getElementById('bookingSection').style.display = 'none';
    document.getElementById('availabilitySection').style.display = 'none';
    document.getElementById('searchSection').style.display = 'none';
    document.getElementById('rescheduleSection').style.display = 'none';
    document.getElementById('cancelSection').style.display = 'none';
    document.getElementById('rateSection').style.display = 'none';
    document.getElementById('reportSection').style.display = 'none';
    document.getElementById('confirmationSection').style.display = 'none';
}

// Show Welcome Section
function backToWelcome() {
    hideAllSections();
    document.getElementById('welcomeSection').style.display = 'block';
    document.getElementById('servicesSection').style.display = 'block';
    resetBookingFlow();
}

// Show Services
async function loadServices() {
    try {
        const response = await apiCall('/services');
        if (response.success) {
            displayServices(response.data);
        }
    } catch (error) {
        console.error('Error loading services:', error);
    }
}

function displayServices(services) {
    const servicesGrid = document.getElementById('servicesGrid');
    servicesGrid.innerHTML = '';

    services.forEach(service => {
        const serviceCard = document.createElement('div');
        serviceCard.className = 'service-card';
        serviceCard.innerHTML = `
            <div class="service-icon">${service.icon}</div>
            <h3>${service.name}</h3>
            <p class="service-description">${service.description}</p>
            <p class="service-price">£${service.price}</p>
        `;
        servicesGrid.appendChild(serviceCard);
    });
}

// Show Booking Form
async function showBookingForm() {
    try {
        showLoading();
        // Load schedule to get current service info
        const response = await apiCall('/schedule/week/current');
        if (response.success) {
            currentSchedule = response.data;
        }
    } catch (error) {
        console.error('Error loading schedule:', error);
    } finally {
        hideLoading();
    }

    hideAllSections();
    document.getElementById('bookingSection').style.display = 'block';
    
    // Reset form
    document.getElementById('bookingForm').reset();
    document.getElementById('schedulesContainer').style.display = 'none';
    document.getElementById('timeSelectGroup').style.display = 'none';
    document.getElementById('bookingActionsGroup').style.display = 'none';
    document.getElementById('bookingConfirmation').style.display = 'none';
    document.getElementById('ratingForm').style.display = 'none';
    
    // Set min date to today and only allow weekends
    const today = new Date();
    const todayStr = today.toISOString().split('T')[0];
    document.getElementById('bookingDatePicker').min = todayStr;
    
    // Set up date restriction to weekends only
    const bookingDatePicker = document.getElementById('bookingDatePicker');
    bookingDatePicker.onchange = function(e) {
        if (e.target.value) {
            const dayOfWeek = getDayOfWeekFromDateString(e.target.value);
            
            // If not a weekend (0=Sunday, 6=Saturday), reject it
            if (dayOfWeek !== 0 && dayOfWeek !== 6) {
                alert('⚠️ Lessons are only available on Saturdays and Sundays. Please select a weekend date.');
                e.target.value = '';
                return;
            }
            displayBookingSchedules();
        }
    };
}

// Display all day schedules (Saturday and Sunday)
function displayAllDaySchedules() {
    if (!currentSchedule) return;

    // Display Saturday schedule
    const saturdayDay = currentSchedule.days.find(d => d.day === 'Saturday');
    if (saturdayDay) {
        displayDayScheduleTable('saturdayScheduleBody', saturdayDay);
    }

    // Display Sunday schedule
    const sundayDay = currentSchedule.days.find(d => d.day === 'Sunday');
    if (sundayDay) {
        displayDayScheduleTable('sundayScheduleBody', sundayDay);
    }
}

// Display schedule for a specific day
function displayDayScheduleTable(elementId, daySchedule) {
    const tbody = document.getElementById(elementId);
    tbody.innerHTML = '';

    daySchedule.timeSlots.forEach(slot => {
        const row = document.createElement('tr');
        
        let availabilityClass = 'availability-full';
        if (slot.availability === 0) {
            availabilityClass = 'availability-full-booked';
        } else if (slot.availability < 2) {
            availabilityClass = 'availability-limited';
        }

        row.innerHTML = `
            <td>${slot.time}</td>
            <td>${slot.exercise}</td>
            <td>${slot.bookings}/${slot.maxCapacity}</td>
            <td><span class="availability-badge ${availabilityClass}">${slot.availability}</span></td>
        `;
        tbody.appendChild(row);
    });
}

// Display schedule when booking date is selected
async function displayBookingSchedules() {
    const selectedDate = document.getElementById('bookingDatePicker').value;
    
    if (!selectedDate) {
        document.getElementById('schedulesContainer').style.display = 'none';
        document.getElementById('timeSelectGroup').style.display = 'none';
        document.getElementById('bookingActionsGroup').style.display = 'none';
        return;
    }

    // Check if weekend
    const dayOfWeek = getDayOfWeekFromDateString(selectedDate);
    
    if (dayOfWeek !== 0 && dayOfWeek !== 6) {
        alert('⚠️ Lessons are only available on Saturdays and Sundays.');
        return;
    }

    // Get day name
    const dayName = dayOfWeek === 6 ? 'Saturday' : 'Sunday';
    
    // Set hidden form fields
    document.getElementById('dayInput').value = dayName;
    document.getElementById('dateInput').value = selectedDate;

    try {
        showLoading();
        // Fetch schedule for the selected date's week
        const response = await apiCall('/schedule/date/' + selectedDate);
        
        if (!response.success) {
            alert('Failed to load schedule');
            return;
        }
        
        currentSchedule = response.data;
        
        // Find the day schedule that matches this date
        const daySchedule = currentSchedule.days.find(d => d.date === selectedDate);
        
        if (daySchedule) {
            // Format date for display
            const dateStr = new Date(selectedDate).toLocaleDateString('en-US', { 
                weekday: 'long', 
                year: 'numeric', 
                month: 'long', 
                day: 'numeric' 
            });
            
            // Set header
            document.getElementById('selectedDateHeader').textContent = `for ${dateStr}`;
            
            // Display schedule for selected date
            displayDayScheduleTable('selectedDateScheduleBody', daySchedule);
            
            // Show schedules container
            document.getElementById('schedulesContainer').style.display = 'block';
            document.getElementById('timeSelectGroup').style.display = 'block';
            document.getElementById('bookingActionsGroup').style.display = 'block';
            
            // Scroll to schedule
            setTimeout(() => {
                document.getElementById('schedulesContainer').scrollIntoView({ behavior: 'smooth', block: 'start' });
            }, 100);
        } else {
            // If date not found in current week, try to generate schedule for this week
            alert('⚠️ Schedule not available for this date. Please select a weekend date.');
        }
    } catch (error) {
        console.error('Error loading schedule:', error);
        alert('Error loading schedule: ' + error.message);
    } finally {
        hideLoading();
    }
}

// Refresh booking schedule to show updated availability
async function refreshBookingSchedule() {
    try {
        const selectedDate = document.getElementById('bookingDatePicker').value;
        if (!selectedDate) {
            console.log('No date selected in bookingDatePicker');
            return;
        }
        
        console.log('Refreshing schedule for date:', selectedDate);
        
        // Reload schedule for the selected date from backend
        const response = await apiCall('/schedule/date/' + selectedDate);
        if (response.success) {
            currentSchedule = response.data;
            console.log('Received schedule with', currentSchedule.days.length, 'days');
            
            // Update displayed schedule if it exists
            const daySchedule = currentSchedule.days.find(d => d.date === selectedDate);
            if (daySchedule) {
                console.log('Found matching day schedule for', selectedDate);
                console.log('Availability for this day:', 
                    daySchedule.timeSlots.map(s => `${s.time}: ${s.availability}`).join(', '));
                displayDayScheduleTable('selectedDateScheduleBody', daySchedule);
            } else {
                console.warn('No matching day found for date', selectedDate);
                console.log('Available dates:', currentSchedule.days.map(d => d.date).join(', '));
            }
        } else {
            console.error('Failed to refresh schedule:', response.message);
        }
    } catch (error) {
        console.error('Error refreshing schedule:', error);
    }
}

// Display schedules when day is selected (deprecated - kept for backward compatibility)
function displayDaySchedules() {
    // This function is no longer used with the calendar picker
}

// Update available services based on selected day and time (dummy function for form)
function updateAvailableServices() {
    const day = document.getElementById('daySelect').value;
    const time = document.getElementById('timeSelect').value;

    if (day && time && currentSchedule) {
        const daySchedule = currentSchedule.days.find(d => d.day === day);
        if (daySchedule) {
            const timeSlot = daySchedule.timeSlots.find(t => t.time === time);
            if (timeSlot) {
                console.log('Selected:', day, time, timeSlot.exercise);
            }
        }
    }
}

// Submit Booking
async function submitBooking(event) {
    event.preventDefault();

    const name = document.getElementById('nameInput').value;
    const phone = document.getElementById('phoneInput').value;
    const day = document.getElementById('dayInput').value;
    const date = document.getElementById('dateInput').value;
    const time = document.getElementById('timeSelect').value;

    console.log('submitBooking - name:', name, 'phone:', phone, 'day:', day, 'date:', date, 'time:', time);

    if (!name || !day || !date || !time) {
        alert('Please fill in all fields');
        return;
    }

    // Get service and price from schedule
    if (!currentSchedule) {
        alert('Schedule not loaded. Please try again.');
        return;
    }

    // Find the specific date's schedule
    const daySchedule = currentSchedule.days.find(d => d.date === date);
    if (!daySchedule) {
        console.error('No day schedule found for date:', date);
        alert('Invalid date selected');
        return;
    }

    const timeSlot = daySchedule.timeSlots.find(t => t.time === time);
    if (!timeSlot) {
        console.error('No time slot found for time:', time);
        alert('Invalid time selected');
        return;
    }

    // Check if slot is available
    if (timeSlot.availability <= 0) {
        alert('❌ No slots available for this time. Please select another time.');
        return;
    }

    // Get service details
    const service = timeSlot.exercise;
    
    try {
        const serviceResponse = await apiCall(`/services/name/${service}`);
        if (!serviceResponse.success) {
            alert('Service not found');
            return;
        }

        const serviceDetails = serviceResponse.data;
        const price = serviceDetails.price;

        // Create booking with specific date
        const booking = {
            name,
            phone,
            service: service,
            day: day,
            date: date,
            timeSlot: time,
            price: price
        };

        console.log('Sending booking request:', JSON.stringify(booking));
        showLoading();
        const response = await apiCall('/bookings/create', 'POST', booking);
        
        console.log('Booking response:', response);
        
        if (response.success) {
            currentBooking = response.data;
            console.log('Booking created successfully, refreshing schedule...');
            // Refresh schedule to show updated availability
            await refreshBookingSchedule();
            displayBookingSchedules();
            showBookingConfirmation(currentBooking);
        } else {
            // Check if it's a duplicate booking error
            if (response.error && response.error.includes('already have a booking')) {
                alert('⚠️ ' + response.error);
            } else {
                alert('❌ Failed to create booking: ' + response.message);
            }
        }
    } catch (error) {
        console.error('Error creating booking:', error);
        // Check if it's a duplicate booking error
        if (error.message && error.message.includes('already have a booking')) {
            alert('⚠️ ' + error.message);
        } else {
            alert('❌ Error creating booking: ' + error.message);
        }
    } finally {
        hideLoading();
    }
}

// Show Booking Confirmation
function showBookingConfirmation(booking) {
    document.getElementById('bookingForm').style.display = 'none';
    document.getElementById('bookingConfirmation').style.display = 'block';
    document.getElementById('ratingForm').style.display = 'none';

    document.getElementById('confirmBookingId').textContent = booking.id;
    document.getElementById('confirmBookingDetails').innerHTML = 
        `${booking.day.toUpperCase()} ${booking.timeSlot.toUpperCase()} - ${booking.service}`;
    document.getElementById('confirmPrice').textContent = `£${booking.price.toFixed(1)}`;
}

// Open Rating Form
function openRatingForm() {
    document.getElementById('ratingForm').style.display = 'block';
    document.getElementById('ratingMessage').innerHTML = ''; // Clear any previous message
    
    // Reset and enable rating buttons
    const ratingButtons = document.querySelectorAll('.rating-btn');
    ratingButtons.forEach(btn => {
        btn.disabled = false;  // Re-enable the buttons
        btn.style.opacity = '1';  // Restore visibility
        btn.onclick = function() {
            const rating = this.getAttribute('data-rating');
            submitRating(rating);
        };
    });
}

// Submit Rating
async function submitRating(rating) {
    const ratingMessage = document.getElementById('ratingMessage');
    ratingMessage.innerHTML = `✅ Thank you for rating! Your rating: ${rating}/5`;
    
    // Disable rating buttons
    const ratingButtons = document.querySelectorAll('.rating-btn');
    ratingButtons.forEach(btn => {
        btn.disabled = true;
        btn.style.opacity = '0.5';
    });

    // Save rating to backend
    if (currentBooking && currentBooking.id) {
        try {
            const ratingData = {
                rating: parseInt(rating)
            };
            
            const response = await apiCall(`/bookings/${currentBooking.id}/rate`, 'PUT', ratingData);
            if (response.success) {
                console.log('Rating saved successfully');
            }
        } catch (error) {
            console.error('Error saving rating:', error);
        }
    }

    // After 2 seconds, reset and go back to welcome
    setTimeout(() => {
        backToWelcome();
    }, 2000);
}

// Reset Booking Flow
function resetBookingFlow() {
    document.getElementById('bookingForm').style.display = 'block';
    document.getElementById('bookingForm').reset();
    document.getElementById('bookingConfirmation').style.display = 'none';
    document.getElementById('ratingForm').style.display = 'none';
    document.getElementById('ratingMessage').innerHTML = '';
    
    // Reset rating buttons
    const ratingButtons = document.querySelectorAll('.rating-btn');
    ratingButtons.forEach(btn => {
        btn.disabled = false;
        btn.style.opacity = '1';
    });
    
    currentBooking = null;
}

// Show Availability
async function showAvailability() {
    try {
        hideAllSections();
        document.getElementById('availabilitySection').style.display = 'block';
        
        // Set date picker to today
        const today = new Date().toISOString().split('T')[0];
        document.getElementById('availabilityDatePicker').value = today;
        
        await loadWeeklySchedule();
    } catch (error) {
        console.error('Error loading availability:', error);
        alert('Error loading availability: ' + error.message);
    }
}

// Load weekly schedule based on selected date
async function loadWeeklySchedule() {
    try {
        showLoading();
        const selectedDate = document.getElementById('availabilityDatePicker').value;
        
        if (!selectedDate) {
            alert('Please select a date');
            return;
        }

        // Check if selected date is a weekend
        const dayOfWeek = getDayOfWeekFromDateString(selectedDate); // 0 = Sunday, 6 = Saturday
        
        if (dayOfWeek !== 0 && dayOfWeek !== 6) {
            // Not a weekend
            document.getElementById('scheduleContent').innerHTML = `
                <div class="error-message">
                    <h3>⚠️ No Service Available</h3>
                    <p>Lessons are only available on <strong>Saturdays</strong> and <strong>Sundays</strong>.</p>
                    <p>Please select a weekend date to view available services.</p>
                </div>
            `;
            hideLoading();
            return;
        }

        const response = await apiCall('/schedule/date/' + selectedDate);
        
        if (response.success) {
            displayWeekendSchedule(response.data, selectedDate);
        } else {
            alert('Failed to load schedule');
        }
    } catch (error) {
        console.error('Error loading schedule:', error);
        alert('Error loading schedule: ' + error.message);
    } finally {
        hideLoading();
    }
}

// Display Weekend Schedule with real-time booking data
function displayWeekendSchedule(schedule, selectedDate) {
    const scheduleContent = document.getElementById('scheduleContent');
    const selected = new Date(selectedDate);
    const dayOfWeek = selected.getDay();
    const dayName = dayOfWeek === 6 ? 'Saturday' : 'Sunday';
    
    // Find the EXACT matching date in schedule
    const daySchedule = schedule.days.find(d => d.date === selectedDate);
    
    if (!daySchedule) {
        scheduleContent.innerHTML = `
            <div class="error-message">
                <h3>⚠️ Schedule Not Available</h3>
                <p>Schedule for ${dayName} ${selectedDate} is not currently available.</p>
            </div>
        `;
        return;
    }
    
    // Format the date
    const dateStr = new Date(selectedDate).toLocaleDateString('en-US', { 
        weekday: 'long', 
        year: 'numeric', 
        month: 'long', 
        day: 'numeric' 
    });
    
    let html = `<h3 style="color: #667eea; margin: 1.5rem 0;">${dayName} Schedule - ${dateStr}</h3>`;
    html += '<div class="weekend-schedule">';
    html += '<table class="schedule-table booking-schedule-table">';
    html += `
        <thead>
            <tr>
                <th>Time</th>
                <th>Exercise</th>
                <th>Bookings (Max 4)</th>
                <th>Availability</th>
            </tr>
        </thead>
        <tbody>
    `;
    
    daySchedule.timeSlots.forEach(slot => {
        let availabilityClass = 'availability-badge ';
        let statusIcon = '';
        
        if (slot.availability === 0) {
            availabilityClass += 'availability-full-booked';
            statusIcon = '🔴';
        } else if (slot.availability <= 1) {
            availabilityClass += 'availability-limited';
            statusIcon = '🟡';
        } else {
            availabilityClass += 'availability-available';
            statusIcon = '🟢';
        }
        
        html += `
            <tr>
                <td><strong>${slot.time}</strong></td>
                <td style="color: #667eea; font-weight: bold;">${slot.exercise}</td>
                <td>${slot.bookings}/${slot.maxCapacity}</td>
                <td><span class="${availabilityClass}">${statusIcon} ${slot.availability}</span></td>
            </tr>
        `;
    });
    
    html += `
        </tbody>
    </table>
    </div>
    `;
    
    scheduleContent.innerHTML = html;
}

// Search Bookings
async function showSearchBookings() {
    hideAllSections();
    document.getElementById('searchSection').style.display = 'block';
    document.getElementById('searchResults').innerHTML = '';
}

function showRescheduleForm() {
    hideAllSections();
    document.getElementById('rescheduleSection').style.display = 'block';
    document.getElementById('rescheduleForm').reset();
    document.getElementById('rescheduleMessage').innerHTML = '';
}

function showCancelForm() {
    hideAllSections();
    document.getElementById('cancelSection').style.display = 'block';
    document.getElementById('cancelBookingId').value = '';
    document.getElementById('cancelMessage').innerHTML = '';
}

function showRateForm() {
    hideAllSections();
    document.getElementById('rateSection').style.display = 'block';
    document.getElementById('rateBookingId').value = '';
    document.getElementById('rateInput').value = '';
    document.getElementById('rateMessage').innerHTML = '';
}

async function submitReschedule(event) {
    event.preventDefault();
    const id = document.getElementById('rescheduleBookingId').value.trim();
    const newDate = document.getElementById('rescheduleDate').value;
    const newTimeSlot = document.getElementById('rescheduleTime').value;
    const newService = document.getElementById('rescheduleService').value.trim();

    if (!id || !newDate || !newTimeSlot || !newService) {
        document.getElementById('rescheduleMessage').innerHTML = '<p class="error-message">Please fill in all fields.</p>';
        return;
    }

    try {
        showLoading();
        const response = await apiCall(`/bookings/${id}/reschedule`, 'PUT', {
            newDate,
            newTimeSlot,
            newService
        });
        if (response.success) {
            document.getElementById('rescheduleMessage').innerHTML = '<p class="success-message">Booking rescheduled successfully.</p>';
        } else {
            document.getElementById('rescheduleMessage').innerHTML = `<p class="error-message">${response.message}</p>`;
        }
    } catch (error) {
        console.error('Error rescheduling booking:', error);
        document.getElementById('rescheduleMessage').innerHTML = `<p class="error-message">${error.message}</p>`;
    } finally {
        hideLoading();
    }
}

async function submitCancel() {
    const id = document.getElementById('cancelBookingId').value.trim();
    if (!id) {
        document.getElementById('cancelMessage').innerHTML = '<p class="error-message">Please enter a booking ID.</p>';
        return;
    }

    try {
        showLoading();
        const response = await apiCall(`/bookings/${id}/cancel`, 'PUT');
        if (response.success) {
            document.getElementById('cancelMessage').innerHTML = '<p class="success-message">Booking cancelled successfully.</p>';
        } else {
            document.getElementById('cancelMessage').innerHTML = `<p class="error-message">${response.message}</p>`;
        }
    } catch (error) {
        console.error('Error cancelling booking:', error);
        document.getElementById('cancelMessage').innerHTML = `<p class="error-message">${error.message}</p>`;
    } finally {
        hideLoading();
    }
}

async function submitRatingFromForm() {
    const id = document.getElementById('rateBookingId').value.trim();
    const rating = parseInt(document.getElementById('rateInput').value, 10);

    if (!id || !rating || rating < 1 || rating > 5) {
        document.getElementById('rateMessage').innerHTML = '<p class="error-message">Please enter a valid booking ID and rating between 1 and 5.</p>';
        return;
    }

    try {
        showLoading();
        const response = await apiCall(`/bookings/${id}/rate`, 'PUT', { rating });
        if (response.success) {
            document.getElementById('rateMessage').innerHTML = '<p class="success-message">Rating submitted successfully.</p>';
        } else {
            document.getElementById('rateMessage').innerHTML = `<p class="error-message">${response.message}</p>`;
        }
    } catch (error) {
        console.error('Error rating booking:', error);
        document.getElementById('rateMessage').innerHTML = `<p class="error-message">${error.message}</p>`;
    } finally {
        hideLoading();
    }
}

async function searchBookings() {
    const phone = document.getElementById('searchPhone').value;

    if (!phone) {
        alert('Please enter a phone number');
        return;
    }

    try {
        showLoading();
        const response = await apiCall(`/bookings/phone/${encodeURIComponent(phone)}`);
        
        if (response.success && response.data) {
            const bookings = Array.isArray(response.data) ? response.data : [response.data];
            displaySearchResults(bookings);
        } else {
            document.getElementById('searchResults').innerHTML = '<p>No bookings found for this phone number.</p>';
        }
    } catch (error) {
        console.error('Error searching bookings:', error);
        document.getElementById('searchResults').innerHTML = '<p>Error searching bookings. Please try again.</p>';
    } finally {
        hideLoading();
    }
}

function displaySearchResults(bookings) {
    const resultsDiv = document.getElementById('searchResults');
    
    if (!bookings || bookings.length === 0) {
        resultsDiv.innerHTML = '<p>No bookings found.</p>';
        return;
    }

    let html = '<h3>Your Bookings:</h3>';
    
    bookings.forEach(booking => {
        html += `
            <div class="booking-result">
                <p><strong>Booking ID:</strong> ${booking.id}</p>
                <p><strong>Name:</strong> ${booking.name}</p>
                <p><strong>Service:</strong> ${booking.service}</p>
                <p><strong>Time:</strong> ${booking.day} - ${booking.timeSlot}</p>
                <p><strong>Price:</strong> £${booking.price}</p>
                <p><strong>Status:</strong> <span class="status-${booking.status.toLowerCase()}">${booking.status}</span></p>
            </div>
        `;
    });

    resultsDiv.innerHTML = html;
}

// Close Action
function closeAction() {
    hideAllSections();
    document.getElementById('welcomeSection').style.display = 'block';
    document.getElementById('servicesSection').style.display = 'block';
}

// Scroll to Services
function scrollToServices() {
    document.getElementById('servicesSection').scrollIntoView({ behavior: 'smooth' });
}

// Handle Exit
function handleExit() {
    alert('Thank you for using FLC! Your bookings have been saved.');
    backToWelcome();
}

// Show Report Form
function showReportForm() {
    hideAllSections();
    document.getElementById('reportSection').style.display = 'block';
}

// Generate Report
async function generateReport() {
    const fromDate = document.getElementById('reportFromDate').value;
    const toDate = document.getElementById('reportToDate').value;

    if (!fromDate || !toDate) {
        alert('Please select both from and to dates');
        return;
    }

    // Validate date order
    const from = new Date(fromDate);
    const to = new Date(toDate);
    if (from > to) {
        alert('⚠️ Warning: "To Date" is before "From Date". Dates have been swapped automatically. Generating report...');
    }

    try {
        showLoading();
        const response = await apiCall(`/reports/generate?fromDate=${fromDate}&toDate=${toDate}`);
        
        if (response.success) {
            displayReport(response.data);
        } else {
            alert('Error generating report: ' + response.message);
        }
    } catch (error) {
        console.error('Error generating report:', error);
        alert('Error generating report: ' + error.message);
    } finally {
        hideLoading();
    }
}

// Display Report
function displayReport(reportResponse) {
    const reportContent = document.getElementById('reportContent');
    reportContent.innerHTML = '';

    // Handle new ReportResponse structure with dailyReports and highestIncomeExercise
    const reports = reportResponse.dailyReports || reportResponse;
    const highestIncomeExercise = reportResponse.highestIncomeExercise;

    // Store report data for download
    currentReportData = reports;

    if (!reports || reports.length === 0) {
        reportContent.innerHTML = '<p>No data available for the selected date range.</p>';
        return;
    }

    reports.forEach(dayReport => {
        const dayDiv = document.createElement('div');
        dayDiv.className = 'day-report';

        // Day header
        const headerDiv = document.createElement('div');
        headerDiv.className = 'day-report-header';
        headerDiv.textContent = `${dayReport.day} - ${dayReport.date}`;
        dayDiv.appendChild(headerDiv);

        // Create table
        const table = document.createElement('table');
        table.className = 'report-table';

        // Table header
        const thead = document.createElement('thead');
        thead.innerHTML = `
            <tr>
                <th>Time</th>
                <th>Exercise</th>
                <th>Bookings</th>
                <th>Income</th>
                <th>Average Rating</th>
            </tr>
        `;
        table.appendChild(thead);

        // Table body
        const tbody = document.createElement('tbody');
        dayReport.timeSlots.forEach(slot => {
            const row = document.createElement('tr');
            const ratingText = slot.averageRating ? slot.averageRating + '/5' : 'N/A';
            row.innerHTML = `
                <td>${slot.time}</td>
                <td>${slot.exercise}</td>
                <td>${slot.bookings}</td>
                <td>£${slot.income.toFixed(2)}</td>
                <td>${ratingText}</td>
            `;
            tbody.appendChild(row);
        });
        table.appendChild(tbody);

        dayDiv.appendChild(table);
        reportContent.appendChild(dayDiv);
    });
    
    // Display highest-income exercise summary
    if (highestIncomeExercise) {
        const summaryDiv = document.createElement('div');
        summaryDiv.className = 'highest-income-summary';
        
        const summaryTitle = document.createElement('h3');
        summaryTitle.textContent = '💰 Highest Income Exercise';
        summaryDiv.appendChild(summaryTitle);
        
        const summaryContent = document.createElement('div');
        summaryContent.className = 'summary-content';
        summaryContent.innerHTML = `
            <div class="summary-item">
                <label>Exercise:</label>
                <strong>${highestIncomeExercise.exercise}</strong>
            </div>
            <div class="summary-item">
                <label>Total Income:</label>
                <strong>£${highestIncomeExercise.totalIncome.toFixed(2)}</strong>
            </div>
            <div class="summary-item">
                <label>Total Bookings:</label>
                <strong>${highestIncomeExercise.totalBookings}</strong>
            </div>
        `;
        summaryDiv.appendChild(summaryContent);
        reportContent.appendChild(summaryDiv);
    }
    
    // Show download button
    const reportActions = document.getElementById('reportActions');
    const reportActionsNoData = document.getElementById('reportActionsNoData');
    reportActions.style.display = 'block';
    reportActionsNoData.style.display = 'none';
}

function downloadReport() {
    if (!currentReportData || currentReportData.length === 0) {
        alert('No report data to download');
        return;
    }

    // Get date range from inputs
    const fromDate = document.getElementById('reportFromDate').value;
    const toDate = document.getElementById('reportToDate').value;

    // Initialize jsPDF
    const { jsPDF } = window.jspdf;
    const doc = new jsPDF();

    // Set up document
    let yPosition = 20;
    const pageWidth = doc.internal.pageSize.width;
    const pageHeight = doc.internal.pageSize.height;
    const margin = 20;

    // Title
    doc.setFontSize(18);
    doc.setFont('helvetica', 'bold');
    doc.text('Furze Field Leisure Centre - Report', pageWidth / 2, yPosition, { align: 'center' });
    yPosition += 15;

    // Date range
    doc.setFontSize(12);
    doc.setFont('helvetica', 'normal');
    doc.text(`Report Period: ${fromDate} to ${toDate}`, pageWidth / 2, yPosition, { align: 'center' });
    yPosition += 20;

    // Calculate totals for summary
    let totalBookings = 0;
    let totalIncome = 0;
    let ratingCount = 0;
    let ratingSum = 0;

    currentReportData.forEach(dayReport => {
        dayReport.timeSlots.forEach(slot => {
            totalBookings += slot.bookings;
            totalIncome += slot.income;
            if (slot.averageRating) {
                ratingSum += slot.averageRating;
                ratingCount++;
            }
        });
    });

    const avgRating = ratingCount > 0 ? (ratingSum / ratingCount).toFixed(2) : 'N/A';

    // Process each day's data
    currentReportData.forEach((dayReport, dayIndex) => {
        // Check if we need a new page
        if (yPosition > pageHeight - 60) {
            doc.addPage();
            yPosition = 20;
        }

        // Day header
        doc.setFontSize(14);
        doc.setFont('helvetica', 'bold');
        doc.text(`${dayReport.day} - ${dayReport.date}`, margin, yPosition);
        yPosition += 10;

        // Table headers
        doc.setFontSize(10);
        doc.setFont('helvetica', 'bold');
        const headers = ['Time', 'Exercise', 'Bookings', 'Income', 'Avg Rating'];
        const columnWidths = [25, 50, 25, 30, 30];
        let xPosition = margin;

        headers.forEach((header, index) => {
            doc.text(header, xPosition, yPosition);
            xPosition += columnWidths[index];
        });

        yPosition += 5;

        // Draw header line
        doc.line(margin, yPosition, pageWidth - margin, yPosition);
        yPosition += 5;

        // Table data
        doc.setFont('helvetica', 'normal');
        dayReport.timeSlots.forEach(slot => {
            // Check if we need a new page for this row
            if (yPosition > pageHeight - 20) {
                doc.addPage();
                yPosition = 20;
            }

            xPosition = margin;
            const ratingValue = slot.averageRating ? `${slot.averageRating.toFixed(1)}/5` : 'N/A';
            const incomeValue = `£${slot.income.toFixed(2)}`;
            const rowData = [slot.time, slot.exercise, slot.bookings.toString(), incomeValue, ratingValue];

            rowData.forEach((data, index) => {
                doc.text(data, xPosition, yPosition);
                xPosition += columnWidths[index];
            });

            yPosition += 8;
        });

        yPosition += 10; // Space between days
    });

    // Summary section
    if (yPosition > pageHeight - 60) {
        doc.addPage();
        yPosition = 20;
    }

    doc.setFontSize(14);
    doc.setFont('helvetica', 'bold');
    doc.text('Summary', margin, yPosition);
    yPosition += 15;

    doc.setFontSize(12);
    doc.setFont('helvetica', 'normal');
    const summaryData = [
        ['Total Bookings:', totalBookings.toString()],
        ['Total Income:', `£${totalIncome.toFixed(2)}`],
        ['Average Rating:', `${avgRating}/5`],
        ['Report Period:', `${fromDate} to ${toDate}`]
    ];

    summaryData.forEach(([label, value]) => {
        doc.text(label, margin, yPosition);
        doc.text(value, margin + 80, yPosition);
        yPosition += 10;
    });

    // Save the PDF
    const filename = `FLC-Report_${fromDate}_to_${toDate}.pdf`;
    doc.save(filename);
}

// Initialize on page load
window.addEventListener('load', function() {
    backToWelcome();
    loadServices();
});

