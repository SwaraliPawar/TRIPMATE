BEGIN EXECUTE IMMEDIATE 'DROP TABLE customizations CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE bookings CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE packages CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE destinations CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE users CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN NULL; END;
/

CREATE TABLE users (
  user_id NUMBER PRIMARY KEY,
  name VARCHAR2(100),
  email VARCHAR2(100) UNIQUE,
  password VARCHAR2(100),
  role VARCHAR2(20),
  phone VARCHAR2(20)
);

CREATE TABLE destinations (
  dest_id NUMBER PRIMARY KEY,
  name VARCHAR2(100),
  country VARCHAR2(50),
  climate VARCHAR2(50),
  best_season VARCHAR2(50),
  image_url VARCHAR2(300)
);

CREATE TABLE packages (
  pkg_id NUMBER PRIMARY KEY,
  dest_id NUMBER,
  name VARCHAR2(100),
  type VARCHAR2(20),
  base_price NUMBER,
  duration_days NUMBER,
  highlights VARCHAR2(500),
  transport_included VARCHAR2(200),
  description VARCHAR2(1000),
  CONSTRAINT fk_packages_dest FOREIGN KEY (dest_id) REFERENCES destinations(dest_id)
);

CREATE TABLE bookings (
  booking_id NUMBER PRIMARY KEY,
  user_id NUMBER,
  pkg_id NUMBER,
  trip_type VARCHAR2(20),
  travel_date DATE,
  people_count NUMBER,
  total_amount NUMBER,
  status VARCHAR2(20),
  group_split_details VARCHAR2(500),
  CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT fk_bookings_pkg FOREIGN KEY (pkg_id) REFERENCES packages(pkg_id)
);

CREATE TABLE customizations (
  custom_id NUMBER PRIMARY KEY,
  booking_id NUMBER,
  added_places VARCHAR2(500),
  adjusted_budget NUMBER,
  discount_applied NUMBER,
  CONSTRAINT fk_customizations_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
);

INSERT INTO destinations VALUES (1, 'Goa', 'India', 'Tropical', 'Winter', 'https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (2, 'Manali', 'India', 'Cold', 'Summer', 'https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (3, 'Kerala', 'India', 'Humid', 'Monsoon', 'https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (4, 'Jaipur', 'India', 'Dry', 'Winter', 'https://images.unsplash.com/photo-1477587458883-47145ed94245?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (5, 'Dubai', 'UAE', 'Hot-Arid', 'Winter', 'https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (6, 'Bali', 'Indonesia', 'Tropical', 'Spring', 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (7, 'Paris', 'France', 'Mild', 'Spring', 'https://images.unsplash.com/photo-1431274172761-fca41d930114?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (8, 'Zurich', 'Switzerland', 'Cold', 'Summer', 'https://images.unsplash.com/photo-1534413340928-7bd74b651f77?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (9, 'Udaipur', 'India', 'Dry', 'Winter', 'https://images.unsplash.com/photo-1599661046827-dacde6976548?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (10, 'Singapore', 'Singapore', 'Tropical', 'All Season', 'https://images.unsplash.com/photo-1525625293386-3f8f99389edd?auto=format&fit=crop&w=1200&q=80');
INSERT INTO destinations VALUES (11, 'Tokyo', 'Japan', 'Temperate', 'Spring', 'https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?auto=format&fit=crop&w=1200&q=80');

INSERT INTO packages VALUES (101, 1, 'Goa Beach Solo', 'SOLO', 12999, 3, 'Baga Beach, Fort Aguada, Sunset cruise', 'Bus, Local Cab', 'Offer 12% | Beach holiday');
INSERT INTO packages VALUES (102, 1, 'Goa Couple Retreat', 'COUPLE', 21999, 4, 'Candolim, Candlelight dinner, Water sports', 'Flight, Airport Transfer', 'Offer 18% | Romantic trip');
INSERT INTO packages VALUES (103, 2, 'Manali Snow Solo', 'SOLO', 15999, 4, 'Solang Valley, Hidimba Temple, Snow points', 'Volvo, Local Cab', 'Offer 15% | Adventure');
INSERT INTO packages VALUES (104, 2, 'Manali Group Explorer', 'GROUP', 31999, 5, 'Rohtang Pass, Rafting, Campfire', 'Volvo, Shared Tempo', 'Offer 22% | Group special');
INSERT INTO packages VALUES (105, 3, 'Kerala Backwater Couple', 'COUPLE', 25999, 5, 'Alleppey houseboat, Munnar tea garden', 'Flight, Hotel transfer', 'Offer 14% | Nature escape');
INSERT INTO packages VALUES (106, 3, 'Kerala Family Group', 'GROUP', 33999, 6, 'Kochi, Thekkady, Houseboat stay', 'Train, Shared cab', 'Offer 16% | Family saver');
INSERT INTO packages VALUES (107, 4, 'Jaipur Heritage Solo', 'SOLO', 13999, 3, 'Amber Fort, City Palace, Hawa Mahal', 'Train, Local transfer', 'Offer 10% | Culture tour');
INSERT INTO packages VALUES (108, 4, 'Jaipur Royal Couple', 'COUPLE', 22999, 4, 'Palace stay, Chokhi Dhani, Shopping', 'Flight, Cab', 'Offer 17% | Royal vibe');
INSERT INTO packages VALUES (109, 5, 'Dubai Couple Luxury', 'COUPLE', 56999, 5, 'Burj Khalifa, Marina Cruise, Desert Safari', 'Flight, Hotel Transfer', 'Offer 25% | Premium winter');
INSERT INTO packages VALUES (110, 5, 'Dubai Group Saver', 'GROUP', 78999, 6, 'City Tour, Safari, Shopping Festival', 'Flight, Metro Card', 'Offer 20% | Group deal');
INSERT INTO packages VALUES (111, 6, 'Bali Solo Retreat', 'SOLO', 46999, 6, 'Ubud, Tanah Lot, Beach clubs', 'Flight, Scooter', 'Offer 15% | Spring break');
INSERT INTO packages VALUES (112, 6, 'Bali Couple Bliss', 'COUPLE', 61999, 6, 'Nusa Penida, Sunset dinner, Spa', 'Flight, Private transfer', 'Offer 19% | Couple favorite');
INSERT INTO packages VALUES (113, 7, 'Paris Romantic Classic', 'COUPLE', 68999, 6, 'Eiffel Tower, Seine Cruise, Louvre', 'Flight, Metro Pass', 'Offer 14% | Spring romance');
INSERT INTO packages VALUES (114, 7, 'Paris Budget Solo', 'SOLO', 54999, 5, 'Montmartre, River walk, Museums', 'Flight, Transit pass', 'Offer 11% | Solo value');
INSERT INTO packages VALUES (115, 8, 'Zurich Alps Couple', 'COUPLE', 72999, 7, 'Lake Zurich, Jungfrau, Lucerne', 'Flight, Swiss pass', 'Offer 16% | Alps luxury');
INSERT INTO packages VALUES (116, 8, 'Zurich Group Explorer', 'GROUP', 85999, 7, 'Interlaken, Mount Titlis, Rhine falls', 'Flight, Swiss pass', 'Offer 18% | Group alpine');
INSERT INTO packages VALUES (117, 9, 'Udaipur Royal Lakes', 'COUPLE', 23999, 4, 'City Palace, Lake Pichola, Sajjangarh', 'Flight, Private cab', 'Offer 16% | Heritage getaway');
INSERT INTO packages VALUES (118, 9, 'Udaipur Solo Heritage', 'SOLO', 17999, 3, 'Old city walk, Fateh Sagar, Museums', 'Train, Local cab', 'Offer 12% | Culture trail');
INSERT INTO packages VALUES (119, 10, 'Singapore Urban Escape', 'SOLO', 52999, 5, 'Marina Bay, Sentosa, Gardens by the Bay', 'Flight, Metro pass', 'Offer 13% | City deal');
INSERT INTO packages VALUES (120, 10, 'Singapore Family Fun', 'GROUP', 69999, 6, 'Universal Studios, Night Safari, Cruise', 'Flight, Shared transfer', 'Offer 15% | Family combo');
INSERT INTO packages VALUES (121, 11, 'Tokyo Sakura Trail', 'GROUP', 73999, 6, 'Shibuya, Asakusa, Mt Fuji day trip', 'Flight, Rail pass', 'Offer 18% | Spring special');
INSERT INTO packages VALUES (122, 11, 'Tokyo Couple Highlights', 'COUPLE', 78999, 6, 'Tokyo Tower, Odaiba, Hakone', 'Flight, Rail pass', 'Offer 14% | Couple getaway');

INSERT INTO users VALUES (1, 'Admin User', 'admin@tripmate.com', 'admin123', 'ADMIN', '9999999999');
INSERT INTO users VALUES (2, 'Demo User', 'demo@tripmate.com', 'demo123', 'USER', '8888888888');

COMMIT;
