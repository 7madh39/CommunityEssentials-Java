package org.cel;

public class Donation {//تبرّع واحد دخل على النظام

	private String donationId;//رقم التبرّع
	private String donorName;//اسم المتبرّع
	private String receivedDate;//تاريخ استلام التبرع
	private String category;//نوع المادة المتبرّع فيها
	private int quantity;//لكمية المتبرّع فيها

	public Donation(String donationId, String donorName, String receivedDate, String category, int quantity) {

		this.donationId = donationId;
		this.donorName = donorName;
		this.receivedDate = receivedDate;
		this.category = category;
		this.quantity = quantity;
	}

	public String getDonationId() {
		return donationId;
	}

	public String getDonorName() {
		return donorName;
	}

	public String getReceivedDate() {
		return receivedDate;
	}

	public String getCategory() {
		return category;
	}

	public int getQuantity() {
		return quantity;
	}
}
