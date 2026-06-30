package org.cel;

public abstract class person {

	protected String personId;//معرف داخلي للشخص
	protected String fullName;//الاسم الكامل
	protected String phone;//رقم التواصل

	public person(String personId, String fullName, String phone) {
		this.personId = personId;
		this.fullName = fullName;
		this.phone = phone;
	}

	public String getPersonId() {
		return personId;
	}

	public String getFullName() {
		return fullName;
	}

	public String getPhone() {
		return phone;
	}
}
