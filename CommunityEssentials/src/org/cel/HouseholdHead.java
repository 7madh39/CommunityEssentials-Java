package org.cel;

public class HouseholdHead extends person {//يمثّل ربّ الأسرة

	private String nationalId;//رقم الهوية
	private String gender;//ذكر او انثى
	private String dateOfBirth;//تاريخ الميلاد
	private String occupation;//نوع العمل
	private String address;//مكان السكن
	private double monthlyIncome;//الدخل الشهري
	private boolean isEmployed;//هل يعمل؟

	public HouseholdHead(String personId, String fullName, String phone, String nationalId, String gender,
			String dateOfBirth, String occupation, String address, double monthlyIncome, boolean isEmployed) {

		super(personId, fullName, phone);

		this.nationalId = nationalId;
		this.gender = gender;
		this.dateOfBirth = dateOfBirth;
		this.occupation = occupation;
		this.address = address;
		this.monthlyIncome = monthlyIncome;
		this.isEmployed = isEmployed;
	}

	public String getNationalId() {
		return nationalId;
	}

	public String getGender() {
		return gender;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public String getOccupation() {
		return occupation;
	}

	public String getAddress() {
		return address;
	}

	public double getMonthlyIncome() {
		return monthlyIncome;
	}

	public boolean getIsEmployed() {
		return isEmployed;
	}
}
