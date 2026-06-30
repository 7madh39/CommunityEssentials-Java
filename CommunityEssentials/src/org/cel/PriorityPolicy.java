package org.cel;

public class PriorityPolicy {//هذا الكلاس مسؤول عن حساب أولوية الأسرة.
                              //أي أسرة تستاهل المساعدة أكثر؟
	                          //مين يتقدّم قبل مين؟
	public int score(Household h) {//رقم يمثل أولوية الأسرة.
		int score = 0;

		if (h.getHasInfant()) {          //اذا الاسره فيها رضيع بعطيها +2

			score += 2;                 
		}

		if (h.getHasElderly()) {// لو فيها مسن بزيد 2
			score += 2;
		}

		if (h.getHasMedical()) {// لو فيها حاله صحيه زيد 3
			score += 3;
		}

		return score;//يرجع رقم الأهمية.
	}
}
