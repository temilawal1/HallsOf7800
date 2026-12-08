package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShopTest {

    private Shop shop;
    private Player player;
    private Identification identification;

    @BeforeEach
    void setUp() {
        shop = new Shop(new ItemGenerator(), new SplitMixRng(42));
        player = new Player("Shopper", new Position(1, 1));
        identification = new Identification(new SplitMixRng(7));
    }

    @Test
    void buyPriceTest() {
        Potion potion = new Potion(Potion.Kind.HEALING, 2);
        QuestItem questItem = new QuestItem(QuestItem.Kind.DIPLOMA, 1);

        assertEquals(90, Shop.buyPrice(potion));
        assertEquals(1, Shop.buyPrice(questItem));
    }

    
    @Test
    void successfulPurchasePaysGoldAddsItemAndIdentifiesPotionKindTest() {
        player.addGold(45);

        String result = shop.buy(0, player, identification);

        assertTrue(result.contains("You buy"));
        assertEquals(0, player.gold());
        assertEquals(1, player.inventory().size());
        assertEquals(11, shop.stock().size());
        assertTrue(identification.isKnown(Potion.Kind.HEALING));
    }

    @Test
    void insufficientGoldLeavesGoldAndStockUnchangedTest() {
        player.addGold(44);
        int startingStock = shop.stock().size();

        String result = shop.buy(0, player, identification);

        assertTrue(result.contains("45 gold"));
        assertEquals(44, player.gold());
        assertEquals(startingStock, shop.stock().size());
        assertTrue(player.inventory().items().isEmpty());
    }

    @Test
    void sellingQuestItemIsRejectedAndKeepsItemInPackTest() {
        QuestItem page = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2);
        player.inventory().add(page);

        String result = shop.sell(page, player, identification);

        assertTrue(result.contains("couldn't put a price"));
        assertEquals(0, player.gold());
        assertTrue(player.inventory().contains(page));
        assertEquals(2, page.quantity());
    }

    @Test
    void sellingAStackPaysForWholeStackAndMovesItToShopTest() {
        Potion potion = new Potion(Potion.Kind.HEALING, 3);
        player.inventory().add(potion);

        String result = shop.sell(potion, player, identification);

        assertTrue(result.contains("for 45 gold"));
        assertEquals(45, player.gold());
        assertFalse(player.inventory().contains(potion));
        assertTrue(shop.stock().contains(potion));
        assertEquals(13, shop.stock().size());
    }

    @Test
    void equippedItemCannotBeSoldTest() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        player.inventory().add(weapon);
        player.setWeapon(weapon);

        String result = shop.sell(weapon, player, identification);

        assertTrue(result.contains("Take it off first"));
        assertEquals(0, player.gold());
        assertTrue(player.inventory().contains(weapon));
    }

    @Test
    void buyingAnInvalidStockIndexIsRejectedTest() {
        assertTrue(shop.buy(-1, player, identification).contains("Don't have"));
        assertTrue(shop.buy(shop.stock().size(), player, identification).contains("Don't have"));
        assertEquals(0, player.gold());
        assertEquals(12, shop.stock().size());
    }

    @Test
    void sellingAnItemNotInThePackIsRejectedTest() {
        Potion outsidePack = new Potion(Potion.Kind.HEALING, 1);

        String result = shop.sell(outsidePack, player, identification);

        assertTrue(result.contains("don't seem to have"));
        assertEquals(0, player.gold());
    }

    @Test
    void fullPackRejectsPurchaseBeforeSpendingGoldTest() {
        for (int i = 0; i < 18; i++) {
            player.inventory().add(new Wand(Wand.Kind.THROTTLING, 4));
        }
        player.addGold(100);

        String result = shop.buy(0, player, identification);

        assertTrue(result.contains("pack's full"));
        assertEquals(100, player.gold());
        assertEquals(12, shop.stock().size());
    }
}
