package org.cel;

import java.util.ArrayList;

public class IssuanceService {//كأنه دفتر الصرف
                              //بتمنع إن الأسرة تاخد أكثر من المسموح
	private ArrayList<Issuance> issuances;

	public IssuanceService() {
		issuances = new ArrayList<>();
	}

	public void addIssuance(Issuance i) {
		issuances.add(i);
	}

	public ArrayList<Issuance> getAllIssuances() {
		return issuances;
	}

	public ArrayList<Issuance> getIssuancesByHousehold(String householdId) {
		ArrayList<Issuance> result = new ArrayList<>();

		for (Issuance i : issuances) {
			if (i.getHouseholdId().equals(householdId)) {
				result.add(i);
			}
		}

		return result;
	}
}
