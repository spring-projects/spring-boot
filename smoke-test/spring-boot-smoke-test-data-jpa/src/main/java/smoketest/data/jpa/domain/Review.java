/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.data.jpa.domain;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;

import org.springframework.util.Assert;

@Entity
public class Review implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@SequenceGenerator(name = "review_generator", sequenceName = "review_sequence", initialValue = 64)
	@GeneratedValue(generator = "review_generator")
	@SuppressWarnings("NullAway.Init")
	private Long id;

	@ManyToOne(optional = false)
	@SuppressWarnings("NullAway.Init")
	private Hotel hotel;

	@Column(nullable = false, name = "idx")
	@SuppressWarnings("NullAway.Init")
	private int index;

	@Column(nullable = false)
	@Enumerated(EnumType.ORDINAL)
	@SuppressWarnings("NullAway.Init")
	private Rating rating;

	@Column(nullable = false)
	@SuppressWarnings("NullAway.Init")
	private LocalDate checkInDate;

	@Column(nullable = false)
	@Enumerated(EnumType.ORDINAL)
	@SuppressWarnings("NullAway.Init")
	private TripType tripType;

	@Column(nullable = false)
	@SuppressWarnings("NullAway.Init")
	private String title;

	@Column(nullable = false, length = 5000)
	@SuppressWarnings("NullAway.Init")
	private String details;

	protected Review() {
	}

	public Review(Hotel hotel, int index, ReviewDetails details) {
		Assert.notNull(hotel, "'hotel' must not be null");
		Assert.notNull(details, "'details' must not be null");
		this.hotel = hotel;
		this.index = index;
		this.rating = details.getRating();
		this.checkInDate = details.getCheckInDate();
		this.tripType = details.getTripType();
		this.title = details.getTitle();
		this.details = details.getDetails();
	}

	public Hotel getHotel() {
		return this.hotel;
	}

	public int getIndex() {
		return this.index;
	}

	public Rating getRating() {
		return this.rating;
	}

	public void setRating(Rating rating) {
		this.rating = rating;
	}

	public LocalDate getCheckInDate() {
		return this.checkInDate;
	}

	public void setCheckInDate(LocalDate checkInDate) {
		this.checkInDate = checkInDate;
	}

	public TripType getTripType() {
		return this.tripType;
	}

	public void setTripType(TripType tripType) {
		this.tripType = tripType;
	}

	public String getTitle() {
		return this.title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDetails() {
		return this.details;
	}

	public void setDetails(String details) {
		this.details = details;
	}

}
