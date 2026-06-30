package org.cel;

public class Issuance {//عملية توزيع واحدة تمت بالفعل.

	private String issuanceId;//رقم عملية التوزيع
	private String householdId;//الأسرة اللي استلمت
	private String date;//تاريخ التوزيع
	private String category;//شو الصنف اللي توزّع
	private int quantity;//قديش الكمية اللي انصرفت

	public Issuance(String issuanceId, String householdId, String date, String category, int quantity) {

		this.issuanceId = issuanceId;
		this.householdId = householdId;
		this.date = date;
		this.category = category;
		this.quantity = quantity;
	}

	public String getIssuanceId() {
		return issuanceId;
	}

	public String getHouseholdId() {
		return householdId;
	}

	public String getDate() {
		return date;
	}

	public String getCategory() {
		return category;
	}

	public int getQuantity() {
		return quantity;
	}
}
