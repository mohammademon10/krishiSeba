/**
 * Homepage API Integration
 * Handles dynamic content loading and user interactions
 */

class KrishiShebaAPI {
    constructor() {
        this.baseURL = window.location.origin;
        this.csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
        this.csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    }

    /**
     * Get CSRF headers for requests
     */
    getHeaders() {
        const headers = {
            'Content-Type': 'application/json'
        };
        
        if (this.csrfToken && this.csrfHeader) {
            headers[this.csrfHeader] = this.csrfToken;
        }
        
        return headers;
    }

    /**
     * Make API request with error handling
     */
    async makeRequest(url, options = {}) {
        try {
            const response = await fetch(url, {
                ...options,
                headers: {
                    ...this.getHeaders(),
                    ...options.headers
                }
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('API request failed:', error);
            throw error;
        }
    }

    /**
     * Get dashboard statistics for homepage
     */
    async getDashboardStats() {
        try {
            const response = await this.makeRequest(`${this.baseURL}/api/stats/public`);
            return response.data;
        } catch (error) {
            console.error('Failed to fetch dashboard stats:', error);
            // Return default values if API fails
            return {
                farmers: 5000,
                retailers: 300,
                equipment: 1200,
                districts: 64
            };
        }
    }

    /**
     * Get equipment list for browsing
     */
    async getEquipment(page = 0) {
        try {
            const response = await this.makeRequest(
                `${this.baseURL}/api/equipment?page=${page}&sortBy=createdAt&sortDir=desc`
            );
            return response.data;
        } catch (error) {
            console.error('Failed to fetch equipment:', error);
            throw error;
        }
    }

    /**
     * Search equipment with filters
     */
    async searchEquipment(filters = {}) {
        try {
            const params = new URLSearchParams();
            
            Object.keys(filters).forEach(key => {
                if (filters[key] !== null && filters[key] !== undefined && filters[key] !== '') {
                    params.append(key, filters[key]);
                }
            });

            const response = await this.makeRequest(
                `${this.baseURL}/api/equipment/search?${params.toString()}`
            );
            return response.data;
        } catch (error) {
            console.error('Failed to search equipment:', error);
            throw error;
        }
    }

    /**
     * Submit contact form
     */
    async submitContactForm(formData) {
        try {
            const response = await this.makeRequest(`${this.baseURL}/api/contact`, {
                method: 'POST',
                body: JSON.stringify(formData)
            });
            return response;
        } catch (error) {
            console.error('Failed to submit contact form:', error);
            throw error;
        }
    }
}

// Initialize API client
const api = new KrishiShebaAPI();

/**
 * Homepage functionality
 */
class Homepage {
    constructor() {
        this.init();
    }

    async init() {
        await this.loadDynamicStats();
        await this.loadEquipmentPreview();
        this.standardizeSignupButtonText();
        this.setupEventListeners();
        this.setupMobileMenu();
    }
    
    /**
     * Map equipment type to a local image from /static/images/
     * Handles compound types like DISC_HARROW, POWER_TILLER, ROTARY_MOWER etc.
     */
    getEquipmentImage(eq) {
        // Use server-provided image if available
        if (eq.imageUrls && eq.imageUrls.length > 0) return eq.imageUrls[0];

        const allImages = [
            '/images/farm-tractor-advertisment-background-with-copy-space-free-photo.jpg',
            '/images/1693308763_54787cf060b75aa6be2a.jpg',
            '/images/5bd38ef7-7df8-4f00-a31e-1af85c69e951.webp',
            '/images/51039379118_5237bc27a3_o-47b70524349747caa9883fda420f3cb5.jpg',
            '/images/ImageForArticle_781_17605319478919641.webp',
        ];

        // Keyword-based matching (finds TRACTOR in DISC_HARROW -> no, TILLER in POWER_TILLER -> yes)
        const type = (eq.type || '').toUpperCase();
        if (type.includes('TRACTOR') || type.includes('CULTIVAT') || type.includes('HARROW') || type.includes('PLOW'))
            return allImages[1]; // Mahindra red tractor plowing
        if (type.includes('TILLER') || type.includes('SEEDER') || type.includes('PLANTER') || type.includes('ROTARY'))
            return allImages[2]; // Green seeder/tiller
        if (type.includes('HARVEST') || type.includes('THRESH') || type.includes('COMBINE') || type.includes('REAPER'))
            return allImages[3]; // Large harvester
        if (type.includes('SPRAY') || type.includes('IRRIG') || type.includes('PUMP') || type.includes('MIST'))
            return allImages[4]; // Aerial sprayer in green fields

        // Deterministic fallback based on equipment id so each card gets a real photo
        const idx = Math.abs((eq.id || 0) + (eq.name || '').charCodeAt(0)) % allImages.length;
        return allImages[idx];
    }

    /**
     * Load top equipment previews on homepage
     */
    async loadEquipmentPreview() {
        const grid = document.getElementById('equipment-preview-grid');
        if (!grid) return;
        
        try {
            const response = await api.makeRequest('/api/public/equipment?page=0&size=6&sort=id,desc');
            // Check if response has standard wrapper structure {status, data: {content}}
            const equipmentList = response.data && response.data.content ? response.data.content : (response.content || []);
            
            if (equipmentList.length === 0) {
                grid.innerHTML = '<div class="text-center" style="grid-column: 1 / -1;"><p>No equipment available at the moment.</p></div>';
                return;
            }
            
            grid.innerHTML = equipmentList.map((eq, index) => `
                <div class="feature-card card fade-in" style="animation-delay: ${0.1 * (index + 1)}s; animation-play-state: running; overflow: hidden; cursor: pointer;" onclick="window.location='/equipment/${eq.id}'">
                    <div style="height: 200px; overflow: hidden; position: relative;">
                        <img src="${this.getEquipmentImage(eq)}" alt="${eq.name}"
                             style="width:100%; height:100%; object-fit:cover; transition: transform 0.4s ease;"
                             onmouseover="this.style.transform='scale(1.08)'" onmouseout="this.style.transform='scale(1)'"
                             onerror="this.src='/images/farm-tractor-advertisment-background-with-copy-space-free-photo.jpg'">
                        <div style="position:absolute;top:10px;right:10px;">
                            <span style="background:${eq.available ? '#16a34a' : '#dc2626'};color:white;font-size:0.7rem;font-weight:700;padding:0.2rem 0.6rem;border-radius:50px;">
                                ${eq.available ? '✔ Available' : '✖ Unavailable'}
                            </span>
                        </div>
                        <div style="position:absolute;top:10px;left:10px;">
                            <span style="background:rgba(0,0,0,0.55);color:white;font-size:0.7rem;font-weight:600;padding:0.2rem 0.55rem;border-radius:50px;backdrop-filter:blur(4px);">
                                ${eq.type || 'Equipment'}
                            </span>
                        </div>
                    </div>
                    <div class="card-body" style="padding: 1.25rem;">
                        <h3 style="font-size:1rem;font-weight:700;color:#111827;margin-bottom:0.3rem;">${eq.name}</h3>
                        <p style="font-size:0.8rem;color:#9ca3af;margin-bottom:0.6rem;">${eq.brand || ''} ${eq.model || ''}</p>
                        <div style="display:flex;justify-content:space-between;align-items:center;">
                            <span style="font-size:1.1rem;font-weight:800;color:#2e7d32;">৳${(eq.pricePerDay||0).toLocaleString()}<span style="font-size:0.75rem;font-weight:500;color:#9ca3af;">/day</span></span>
                            <span style="font-size:0.75rem;color:#6b7280;"><i class="bi bi-geo-alt"></i> ${eq.city || '—'}</span>
                        </div>
                    </div>
                </div>
            `).join('');
            
        } catch (error) {
            console.error('Failed to load equipment preview:', error);
            grid.innerHTML = '<div class="text-center text-danger" style="grid-column: 1 / -1;"><p>Failed to load equipment.</p></div>';
        }
    }

    /**
     * Standardize all 'Get Started' buttons/links to 'Sign Up'
     */
    standardizeSignupButtonText() {
        // Update all anchor or button elements with text 'Get Started' to 'Sign Up'
        const elements = Array.from(document.querySelectorAll('a, button'));
        elements.forEach(el => {
            if (el.textContent && el.textContent.trim() === 'Get Started') {
                el.textContent = 'Sign Up';
            }
        });
    }

    /**
     * Load dynamic statistics from backend
     */
    async loadDynamicStats() {
        try {
            const stats = await api.getDashboardStats();
            this.updateStatsDisplay(stats);
        } catch (error) {
            console.error('Failed to load dynamic stats:', error);
            // Keep default static values if API fails
        }
    }

    /**
     * Update statistics display with real data
     */
    updateStatsDisplay(stats) {
        const statCards = document.querySelectorAll('.stat-card');
        
        if (statCards.length >= 4) {
            // Update farmers count
            const farmersCard = statCards[0].querySelector('.stat-number');
            if (farmersCard && stats.farmers) {
                farmersCard.textContent = this.formatNumber(stats.farmers) + '+';
            }

            // Update equipment count
            const equipmentCard = statCards[1].querySelector('.stat-number');
            if (equipmentCard && stats.equipment) {
                equipmentCard.textContent = this.formatNumber(stats.equipment) + '+';
            }

            // Update retailers count
            const retailersCard = statCards[2].querySelector('.stat-number');
            if (retailersCard && stats.retailers) {
                retailersCard.textContent = this.formatNumber(stats.retailers) + '+';
            }

            // Update districts count
            const districtsCard = statCards[3].querySelector('.stat-number');
            if (districtsCard && stats.districts) {
                districtsCard.textContent = stats.districts.toString();
            }
        }
    }

    /**
     * Format numbers for display
     */
    formatNumber(num) {
        if (num >= 1000) {
            return Math.floor(num / 1000) + 'K';
        }
        return num.toString();
    }

    /**
     * Setup event listeners for interactive elements
     */
    setupEventListeners() {
        // Navigation links
        this.setupNavigationLinks();
        
        // Hero action buttons
        this.setupHeroButtons();
        
        // CTA buttons
        this.setupCTAButtons();
        
        // Smooth scrolling for anchor links
        this.setupSmoothScrolling();
    }

    /**
     * Setup navigation link handlers
     */
    setupNavigationLinks() {
        const navLinks = document.querySelectorAll('.nav-link');
        
        navLinks.forEach(link => {
            link.addEventListener('click', (e) => {
                const href = link.getAttribute('href');
                
                // Handle different navigation scenarios
                if (href === '/equipment') {
                    e.preventDefault();
                    this.navigateToEquipment();
                } else if (href === '/contact') {
                    e.preventDefault();
                    this.navigateToContact();
                } else if (href === '/login') {
                    e.preventDefault();
                    this.navigateToLogin();
                }
                // Other links will use default behavior
            });
        });
    }

    /**
     * Setup hero button handlers
     */
    setupHeroButtons() {
        // No interception for signup links; let them work as normal navigation
        // const farmerBtn = document.querySelector('a[href="/signup?role=farmer"]');
        // const retailerBtn = document.querySelector('a[href="/signup?role=retailer"]');
        // (Removed event listeners for signup links)
    }

    /**
     * Setup CTA button handlers
     */
    setupCTAButtons() {
        const browseEquipmentBtn = document.querySelector('a[href="/equipment"]');
        // Only intercept browseEquipmentBtn, let all /signup links work normally
        if (browseEquipmentBtn) {
            browseEquipmentBtn.addEventListener('click', (e) => {
                e.preventDefault();
                this.navigateToEquipment();
            });
        }
    }

    /**
     * Setup smooth scrolling for anchor links
     */
    setupSmoothScrolling() {
        document.querySelectorAll('a[href^="#"]').forEach(anchor => {
            anchor.addEventListener('click', function (e) {
                e.preventDefault();
                const target = document.querySelector(this.getAttribute('href'));
                if (target) {
                    target.scrollIntoView({
                        behavior: 'smooth',
                        block: 'start'
                    });
                }
            });
        });
    }

    /**
     * Setup mobile menu functionality
     */
    setupMobileMenu() {
        const mobileMenuToggle = document.querySelector('.mobile-menu-toggle');
        const navbar = document.querySelector('.navbar');
        
        if (mobileMenuToggle) {
            mobileMenuToggle.addEventListener('click', () => {
                navbar.classList.toggle('mobile-menu-open');
            });
        }
    }

    /**
     * Navigation methods
     */
    navigateToEquipment() {
        // Redirect to the server-rendered equipment catalog page
        window.location.href = '/equipment';
    }

    navigateToContact() {
        // For now, show a message that contact page is being developed
        this.showNotification('Contact page is being developed. Please check back soon!', 'info');
    }

    navigateToLogin() {
        // For now, show a message that login page is being developed
        this.showNotification('Login page is being developed. Please check back soon!', 'info');
    }


    /**
     * Show notification to user
     */
    showNotification(message, type = 'info') {
        // Create notification element
        const notification = document.createElement('div');
        notification.className = `notification notification-${type}`;
        notification.innerHTML = `
            <div class="notification-content">
                <span>${message}</span>
                <button class="notification-close">&times;</button>
            </div>
        `;

        // Add styles
        notification.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: ${type === 'info' ? '#3b82f6' : '#ef4444'};
            color: white;
            padding: 16px 20px;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
            z-index: 1000;
            max-width: 400px;
            animation: slideInRight 0.3s ease-out;
        `;

        // Add to page
        document.body.appendChild(notification);

        // Setup close button
        const closeBtn = notification.querySelector('.notification-close');
        closeBtn.addEventListener('click', () => {
            notification.remove();
        });

        // Auto remove after 5 seconds
        setTimeout(() => {
            if (notification.parentNode) {
                notification.remove();
            }
        }, 5000);
    }
}

// Initialize homepage when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    new Homepage();
});

// Add CSS for notifications
const notificationStyles = document.createElement('style');
notificationStyles.textContent = `
    @keyframes slideInRight {
        from {
            transform: translateX(100%);
            opacity: 0;
        }
        to {
            transform: translateX(0);
            opacity: 1;
        }
    }
    
    .notification-content {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 12px;
    }
    
    .notification-close {
        background: none;
        border: none;
        color: white;
        font-size: 20px;
        cursor: pointer;
        padding: 0;
        width: 24px;
        height: 24px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 4px;
        transition: background-color 0.2s;
    }
    
    .notification-close:hover {
        background-color: rgba(255, 255, 255, 0.2);
    }
`;
document.head.appendChild(notificationStyles);

