package aatnuu.github.liveAsACreeper;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CommandManager implements CommandExecutor
{
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {

        if (command.getName().equalsIgnoreCase("becreeper")) {
            if (args.length != 1) return false;
            String targetName = args[0];
            Player target = LiveAsACreeper.plugin.server.getPlayer(targetName);
            if (target == null) return false;
            LiveAsACreeper.plugin.makePlayerCreeper(target);
            return true;
        }
        return false;
    }
}
