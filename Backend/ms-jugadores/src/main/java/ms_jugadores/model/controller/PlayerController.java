package ms_jugadores.model.controller;

import ms_jugadores.model.Player;
import ms_jugadores.repository.PlayerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/players")
@CrossOrigin(origins = "*")
public class PlayerController {

    private final PlayerRepository playerRepository;

    public PlayerController(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @GetMapping
    public List<Player> getPlayers() {
        return playerRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Player> createPlayer(@RequestBody Player player) {
        player.setId(null); // Fuerza autogeneración de ID en BD
        Player saved = playerRepository.save(player);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Player> updatePlayer(@PathVariable Integer id, @RequestBody Player playerDetails) {
        return playerRepository.findById(id)
                .map(existing -> {
                    existing.setName(playerDetails.getName());
                    existing.setAlias(playerDetails.getAlias());
                    existing.setAvatar(playerDetails.getAvatar());
                    existing.setPoints(playerDetails.getPoints());
                    existing.setQrCount(playerDetails.getQrCount());
                    existing.setPass(playerDetails.getPass());
                    existing.setIsAdmin(playerDetails.getIsAdmin());
                    existing.setIsCreator(playerDetails.getIsCreator());
                    return ResponseEntity.ok(playerRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}