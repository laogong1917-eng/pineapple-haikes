package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.rpg.RpgStyle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;

//dark-fantasy story/dialogue window used by the rpg layer
public class WndRpgStory extends Window {

	private static final int WIDTH = 220;
	private static final int PAD = 7;

	public WndRpgStory( String text ) {
		super();

		ColorBlock bg = new ColorBlock( WIDTH - 8, 10, 0xE614110D );
		bg.x = 4;
		bg.y = 4;
		add( bg );

		ColorBlock line = new ColorBlock( WIDTH - 24, 1, RpgStyle.ACCENT );
		line.x = 12;
		line.y = 6;
		add( line );

		RenderedTextBlock body = PixelScene.renderTextBlock( text, 7 );
		body.maxWidth( WIDTH - 2*PAD );
		body.hardlight( RpgStyle.TEXT );
		body.setPos( PAD, PAD + 4 );
		add( body );

		int h = (int)(body.bottom() + PAD);

		bg.size( WIDTH - 8, h - 4 );

		resize( WIDTH, h + 4 );
	}
}
