package org.cel;

public class Household {//يمثّل أسرة واحدة

	private String householdId;//معرف الأسرة
	private int membersCount;//عدد أفراد الأسرة (كلما زاد العدد → أولوية أعلى غالبًا)
	private boolean hasInfant;//هل يوجد رضيع؟ اذا اه في الو حقيبه بيبي
	private boolean hasElderly;//هل يوجد مسن؟
	private boolean hasMedical;//هل يوجد حالة طبية؟
	private String registeredDate;//تاريخ التسجيل
	private HouseholdHead head;//يمثل الشخص المسؤول عن الأسرة

	public Household(String householdId, int membersCount, boolean hasInfant, boolean hasElderly, boolean hasMedical,
			String registeredDate, HouseholdHead head) {

		this.householdId = householdId;
		this.membersCount = membersCount;
		this.hasInfant = hasInfant;
		this.hasElderly = hasElderly;
		this.hasMedical = hasMedical;
		this.registeredDate = registeredDate;
		this.head = head;
	}

	public String getHouseholdId() {
		return householdId;
	}

	public int getMembersCount() {
		return membersCount;
	}

	public boolean getHasInfant() {
		return hasInfant;
	}

	public boolean getHasElderly() {
		return hasElderly;
	}

	public boolean getHasMedical() {
		return hasMedical;
	}

	public String getRegisteredDate() {
		return registeredDate;
	}

	public HouseholdHead getHead() {
		return head;
	}
}
