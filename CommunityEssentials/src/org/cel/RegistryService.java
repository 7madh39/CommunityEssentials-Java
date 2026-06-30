package org.cel;

import java.util.ArrayList;

public class RegistryService {//دفتر تسجيل الأسر

	private ArrayList<Household> households;

	public RegistryService() {
		households = new ArrayList<>();
	}

	public void register(Household h) {//هاي بتسجّل أسرة جديدة.
		households.add(h);
	}

	public Household find(String householdId) {//بتدوّر على أسرة حسب الـ ID.
		for (Household h : households) {
			if (h.getHouseholdId().equals(householdId)) {
				return h;
			}
		}
		return null;//اذا ما لقيت الاسره
	}

	public ArrayList<Household> listAll() {//ترجع كل الأسر
		return households;
	}
}
