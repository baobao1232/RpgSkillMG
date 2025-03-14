package king.rpgtest.SkillSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import static king.rpgtest.SkillSystem.SkillGui.createSkillGui;
import static king.rpgtest.SkillSystem.SkillGui.createSkillTree;

public class SkillCommand implements CommandExecutor {
    private final Main plugin;
    private final SkillManager skillManager;

    public SkillCommand(Main plugin, SkillManager skillManager) {
        this.skillManager = skillManager;
        this.plugin = plugin;

    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return false;
        }

        Player player = (Player) sender;


        if (cmd.getName().equalsIgnoreCase("skill")) {
            CharacterData playerData = PlayerDataManager.getCharacterData(player);
            if(playerData == null){
                player.sendMessage(PlayerDataManager.rpgprefix + "Không có dữ liệu kỹ năng cho bạn. Hãy kiểm tra lại sau.");
                return true;
            }
            Inventory skill = createSkillGui(player, "Kỹ năng");
            //Inventory skillTree = createSkillTree(player, skillManager.getSkillsList());
            player.openInventory(skill);
            return true;
        }


        return false;
    }

}
