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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hextech.HextechRune;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//shown in the hero window instead of the talent tree while the hextech dungeon challenge is active.
//Rune points are earned exactly like talent points, and are spent here on random rune offers.
public class HextechRunePane extends Component {

	private static final int BTN_H = 20;
	private static final int GAP = 3;

	private RenderedTextBlock points;
	private RenderedTextBlock note;
	private final ArrayList<StyledButton> buttons = new ArrayList<>();
	private final ArrayList<HextechRune> offers = new ArrayList<>();

	public HextechRunePane() {
		super();
		rebuild();
	}

	private void rebuild() {
		clear();
		buttons.clear();
		offers.clear();

		int available = Dungeon.hero != null ? Dungeon.hero.runePointsAvailable() : 0;

		points = PixelScene.renderTextBlock( Messages.get( this, "points", available ), 7 );
		points.hardlight( available > 0 ? 0x33BB33 : 0x999999 );
		add( points );

		note = PixelScene.renderTextBlock( Messages.get( this, available > 0 ? "pick" : "none" ), 6 );
		note.hardlight( 0x999999 );
		add( note );

		if (available > 0 && Dungeon.hero != null) {
			offers.addAll( HextechRune.rollOffers( Dungeon.hero, 3 ) );
		}

		for (final HextechRune rune : offers) {
			StyledButton btn = new StyledButton( Chrome.Type.GREY_BUTTON_TR,
					rune.title() + " (" + rune.rarity.title() + ")", 7 ) {
				@Override
				protected void onClick() {
					confirm( rune );
				}
			};
			btn.textColor( rune.rarity.color );
			add( btn );
			buttons.add( btn );
		}

		layout();
	}

	@Override
	protected void layout() {
		super.layout();

		float pos = 0;
		float w = Math.max( 60, width );

		if (points != null) {
			points.setPos( 0, pos );
			pos += points.height() + GAP;
		}

		if (note != null) {
			note.maxWidth( (int)w );
			note.setPos( 0, pos );
			pos += note.height() + GAP;
		}

		for (StyledButton btn : buttons) {
			btn.setRect( 0, pos, w, BTN_H );
			pos += BTN_H + GAP;
		}
	}

	private void confirm( final HextechRune rune ) {
		GameScene.show( new WndOptions(
				Messages.get( this, "confirm_title" ),
				Messages.get( this, "confirm_desc", rune.title(), rune.rarity.title(), rune.desc() ),
				Messages.get( this, "confirm_yes" ),
				Messages.get( this, "confirm_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				super.onSelect( index );
				if (index == 0 && Dungeon.hero != null) {
					int tier = Dungeon.hero.firstTierWithPoints();
					if (tier > 0) {
						Dungeon.hero.applyRune( rune, tier );
						rebuild();
					}
				}
			}
		} );
	}
}
