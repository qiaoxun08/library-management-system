-- Transaction integrity constraints and database-backed idempotency guards.

ALTER TABLE borrowing
    ADD COLUMN active_book_id INT GENERATED ALWAYS AS (CASE WHEN status = 1 THEN book_id ELSE NULL END) STORED,
    ADD CONSTRAINT chk_borrowing_status CHECK (status IN (1, 2, 3, 4)),
    ADD CONSTRAINT chk_borrowing_renew_count CHECK (renew_count >= 0),
    ADD CONSTRAINT chk_borrowing_fine_amount CHECK (fine_amount >= 0);

CREATE UNIQUE INDEX uk_borrowing_reader_active_book
    ON borrowing (reader_id, active_book_id);

ALTER TABLE reservation
    ADD COLUMN active_book_id INT GENERATED ALWAYS AS (CASE WHEN status IN (0, 1) THEN book_id ELSE NULL END) STORED,
    ADD COLUMN active_seat_id INT GENERATED ALWAYS AS (CASE WHEN status IN (0, 1) THEN seat_id ELSE NULL END) STORED,
    ADD CONSTRAINT chk_reservation_target CHECK (
        (book_id IS NOT NULL AND seat_id IS NULL) OR
        (book_id IS NULL AND seat_id IS NOT NULL)
    ),
    ADD CONSTRAINT chk_reservation_status CHECK (status IN (0, 1, 2, 3, 4));

CREATE UNIQUE INDEX uk_reservation_reader_active_book
    ON reservation (reader_id, active_book_id);
CREATE UNIQUE INDEX uk_reservation_active_seat_slot
    ON reservation (active_seat_id, reservation_date, preferred_time_slot);

ALTER TABLE seat_checkin
    ADD COLUMN active_seat_id INT GENERATED ALWAYS AS (CASE WHEN status = 1 THEN seat_id ELSE NULL END) STORED,
    ADD COLUMN active_reader_id INT GENERATED ALWAYS AS (CASE WHEN status = 1 THEN reader_id ELSE NULL END) STORED,
    ADD COLUMN active_reservation_id INT GENERATED ALWAYS AS (CASE WHEN status = 1 THEN reservation_id ELSE NULL END) STORED,
    ADD CONSTRAINT fk_seat_checkin_reservation FOREIGN KEY (reservation_id) REFERENCES reservation(id),
    ADD CONSTRAINT chk_seat_checkin_status CHECK (status IN (0, 1));

CREATE UNIQUE INDEX uk_seat_checkin_active_seat ON seat_checkin (active_seat_id);
CREATE UNIQUE INDEX uk_seat_checkin_active_reader ON seat_checkin (active_reader_id);
CREATE UNIQUE INDEX uk_seat_checkin_active_reservation ON seat_checkin (active_reservation_id);

ALTER TABLE scheduling
    ADD CONSTRAINT chk_scheduling_time CHECK (end_time > start_time),
    ADD CONSTRAINT chk_scheduling_status CHECK (status IN (0, 1, 2, 3));

ALTER TABLE book_review
    ADD CONSTRAINT chk_book_review_rating CHECK (rating BETWEEN 1 AND 5),
    ADD CONSTRAINT chk_book_review_status CHECK (status IN (0, 1));

ALTER TABLE review_reply
    ADD CONSTRAINT chk_review_reply_status CHECK (status IN (0, 1));

ALTER TABLE reader_follow
    ADD CONSTRAINT chk_reader_follow_not_self CHECK (follower_id <> following_id);
