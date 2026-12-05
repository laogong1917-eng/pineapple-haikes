/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.watabou.utils.Bundle;

//a single story/side quest of the rpg layer
public class Quest {

	public enum Type {
		KILL,     //target = mob simple name, or "*" for any
		COLLECT,  //target = item simple name (Gold counts by quantity)
		REACH,    //target = depth
		SURVIVE   //target = turns to survive
	}

	public enum State {
		LOCKED, ACTIVE, DONE, CLAIMED
	}

	public final String id;
	public final String title;
	public final String desc;
	public final Type type;
	public final String target;
	public final int count;
	public int rewardGold;

	public int progress = 0;
	public State state = State.LOCKED;

	//1-3 stars, 3 = rare/hard quest with a much bigger payout
	public int tier = 1;
	public boolean rare = false;

	public Quest( String id, String title, String desc, Type type, String target, int count, int rewardGold ) {
		this.id = id;
		this.title = title;
		this.desc = desc;
		this.type = type;
		this.target = target;
		this.count = Math.max( 1, count );
		this.rewardGold = rewardGold;
	}

	public String stars() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 3; i++) sb.append( i < tier ? "★" : "☆" );
		return sb.toString();
	}

	public boolean isComplete() {
		return progress >= count;
	}

	public void addProgress( int amount ) {
		if (state != State.ACTIVE) return;
		progress = Math.min( count, progress + amount );
		if (isComplete()) {
			state = State.DONE;
			QuestLog.payReward( this );
		}
	}

	public String progressText() {
		switch (state) {
			case LOCKED:  return "未解锁";
			case ACTIVE:  return "进行中 " + progress + "/" + count;
			case DONE:    return "可领取奖励";
			default:      return "已完成";
		}
	}

	public void storeInBundle( Bundle bundle ) {
		bundle.put( id + "_progress", progress );
		bundle.put( id + "_state", state.name() );
	}

	public void restoreFromBundle( Bundle bundle ) {
		if (bundle.contains( id + "_progress" )) progress = bundle.getInt( id + "_progress" );
		if (bundle.contains( id + "_state" )) {
			try {
				state = State.valueOf( bundle.getString( id + "_state" ) );
			} catch (Exception e) {
				state = State.LOCKED;
			}
		}
	}
}
