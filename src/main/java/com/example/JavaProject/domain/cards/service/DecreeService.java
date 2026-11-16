package com.example.JavaProject.domain.cards.service;

import com.example.JavaProject.data.dto.CheckData;
import com.example.JavaProject.data.dto.OutcomeData;
import com.example.JavaProject.data.loader.GameData;
import com.example.JavaProject.domain.cards.dto.CardData;
import com.example.JavaProject.domain.cards.dto.DecreeUseRequest;
import com.example.JavaProject.domain.cards.dto.DecreeUseResponse;
import com.example.JavaProject.domain.cards.entity.CardStatus;
import com.example.JavaProject.domain.cards.entity.Cards;
import com.example.JavaProject.domain.cards.repository.CardsRepository;
import com.example.JavaProject.domain.characters.entity.CharacterStatus;
import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.characters.entity.PoliticalState;
import com.example.JavaProject.domain.characters.entity.Position;
import com.example.JavaProject.domain.endings.entity.Endings;
import com.example.JavaProject.domain.endings.service.EndingsService;
import com.example.JavaProject.domain.events.dto.FixedEventData;
import com.example.JavaProject.domain.events.entity.EventStatus;
import com.example.JavaProject.domain.events.entity.Events;
import com.example.JavaProject.domain.events.repository.EventsRepository;
import com.example.JavaProject.domain.games.engine.Dice;
import com.example.JavaProject.domain.games.engine.EffectApplier;
import com.example.JavaProject.domain.games.engine.GameRules;
import com.example.JavaProject.domain.games.engine.GameState;
import com.example.JavaProject.domain.games.engine.GameStateLoader;
import com.example.JavaProject.domain.games.entity.CompanyIndicators;
import com.example.JavaProject.domain.games.entity.Games;
import com.example.JavaProject.domain.games.service.ActiveGameFinder;
import com.example.JavaProject.global.enums.CardType;
import com.example.JavaProject.global.enums.Grade;
import com.example.JavaProject.global.exception.BusinessException;
import com.example.JavaProject.global.exception.ErrorCode;
import com.example.JavaProject.global.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 명령(특별지시) 카드의 지급과 사용.
 * 명령은 대상 인물이 정해진 채로 한 장씩 지급되고, 7일 기한 안에 고정 사건에서 이행해 깬다.
 * 명령을 깨면 바로 다음 명령이 지급된다. 같은 사건에서 같은 종류·등급의 카드는 한 번만 깨진다.
 */
@Service
@RequiredArgsConstructor
public class DecreeService {

    /** 이벤트 로그에 명령 지급을 남길 때 쓰는 코드 (JSON 사건이 아니라 시스템 기록) */
    public static final String ISSUE_LOG_CODE = "DECREE_ISSUED";

    private final CardsRepository cardsRepository;
    private final EventsRepository eventsRepository;
    private final ActiveGameFinder activeGameFinder;
    private final GameStateLoader stateLoader;
    private final EffectApplier effectApplier;
    private final EndingsService endingsService;
    private final GameData gameData;
    private final Dice dice;

    /** 새 게임의 명령 카드 덱을 만든다. 해금 방식이 아직 없는 PRESIDENT 카드는 넣지 않는다. */
    public void createDeck(Games game) {
        cardsRepository.saveAll(gameData.cards().values().stream()
                .filter(card -> card.type() == CardType.DECREE && card.grade() != Grade.PRESIDENT)
                .map(card -> new Cards(game, card.id(), CardStatus.IN_DECK))
                .toList());
    }

    /**
     * 손에 명령이 없으면 바로 다음 명령을 지급한다.
     * 더 지급할 수 있는 명령이 없으면 최종 판정으로 게임을 끝내고 그 엔딩을 돌려준다.
     */
    public Optional<Endings> refillHand(Games game, GameState state) {
        if (!cardsRepository.findAllByGameAndStatusOrderByIdAsc(game, CardStatus.IN_HAND).isEmpty()) {
            return Optional.empty();
        }
        if (issueCard(game, state)) {
            return Optional.empty();
        }
        return Optional.of(endingsService.judgeFinal(state));
    }

    /**
     * 덱에서 무작위로 한 장을 뽑고, 대상이 될 수 있는 인물 중 하나를 무작위로 정해 지급한다.
     * 대상이 될 인물이 남지 않은 카드는 뽑지 않는다. 지급할 카드가 없으면 false
     */
    private boolean issueCard(Games game, GameState state) {
        List<Cards> deck = cardsRepository.findAllByGameAndStatusOrderByIdAsc(game, CardStatus.IN_DECK).stream()
                .filter(card -> !eligibleTargets(definition(card), state).isEmpty())
                .toList();
        if (deck.isEmpty()) {
            return false;
        }
        Cards card = deck.get(dice.pick(deck.size()));
        CardData definition = definition(card);
        List<Characters> targets = eligibleTargets(definition, state);
        Characters target = targets.get(dice.pick(targets.size()));
        int deadline = GameRules.deadlineFor(game.getDay());
        card.issue(game.getDay(), deadline, target.getCharacterCode());
        log(game, ISSUE_LOG_CODE, card.getCardCode(), null,
                "총재가 %s 명령을 내렸다. 대상은 %s, %d일차까지 이행해야 한다."
                        .formatted(label(definition), name(target), deadline));
        return true;
    }

    /** 기한이 지난 명령이 손에 남아 있는지 */
    public boolean hasExpiredCard(Games game) {
        return cardsRepository.findAllByGameAndStatusOrderByIdAsc(game, CardStatus.IN_HAND).stream()
                .anyMatch(card -> card.getDeadlineDay() != null && card.getDeadlineDay() < game.getDay());
    }

    /** 아직 해결할 명령(덱 또는 손)이 남았는지 */
    public boolean hasRemainingCards(Games game) {
        return cardsRepository.countByGameAndStatusIn(game, List.of(CardStatus.IN_DECK, CardStatus.IN_HAND)) > 0;
    }

    @Transactional
    public DecreeUseResponse use(Long cardId, DecreeUseRequest request) {
        Games game = activeGameFinder.get();
        Cards card = cardsRepository.findByIdAndGame(cardId, game)
                .orElseThrow(() -> new ResourceNotFoundException("현재 게임에 없는 카드입니다: " + cardId));
        if (card.getStatus() != CardStatus.IN_HAND) {
            throw rule("지금 손에 든 명령 카드가 아닙니다.");
        }
        CardData definition = definition(card);
        FixedEventData event = gameData.fixedEvents().get(request.eventId());
        if (event == null) {
            throw new ResourceNotFoundException("사건을 찾을 수 없습니다: " + request.eventId());
        }
        FixedEventData.Resolution resolution = resolutionFor(event, definition)
                .orElseThrow(() -> rule("'%s'에서는 %s 카드를 받지 않습니다.".formatted(event.name(), label(definition))));

        GameState state = stateLoader.load(game);
        Characters target = findCharacter(state, card.getTargetCode());
        targetProblem(definition, target).ifPresent(problem -> {
            throw rule("지정된 대상에게 명령을 이행할 수 없습니다. " + problem);
        });
        Characters executor = request.executorId() == null || request.executorId().isBlank()
                ? null : findCharacter(state, request.executorId());
        if (executor != null) {
            executorProblem(executor, target).ifPresent(problem -> {
                throw rule(problem);
            });
        }
        CompanyIndicators indicators = game.getIndicators();
        long cost = resolution.cost().budget();
        if (indicators.getBudget() < cost) {
            throw rule("예산이 부족합니다. (필요 %d, 보유 %d)".formatted(cost, indicators.getBudget()));
        }
        boolean consumed = !alreadyBroken(game, event.id(), definition);

        indicators.setBudget(indicators.getBudget() - cost);
        Check check = roll(resolution, executor);
        OutcomeData outcome = check.success() ? resolution.success() : resolution.failure();
        effectApplier.apply(outcome.effects(), state, target);
        if (executor != null) {
            PoliticalState executorState = executor.getPoliticalState();
            executorState.setFatigue(Math.min(100, executorState.getFatigue() + GameRules.EXECUTOR_FATIGUE));
        }
        if (consumed) {
            card.resolve(game.getTurn(), event.id(), check.success());
        }

        String summary = summary(event, definition, resolution, target, executor, check, consumed);
        log(game, event.id(), card.getCardCode(), executor, summary);

        Optional<Endings> ending = endingsService.judgeOngoing(state);
        if (ending.isEmpty()) {
            ending = refillHand(game, state);
        }
        return new DecreeUseResponse(check.success(), consumed, check.chance(), check.roll(), summary,
                ending.map(Endings::getEndingCode).orElse(null));
    }

    // ---------------------------------------------------------------- 화면(보드)과 공유하는 규칙

    public CardData definition(Cards card) {
        return gameData.cards().get(card.getCardCode());
    }

    /** 이 카드를 받아 주는 고정 사건 */
    public List<FixedEventData> usableEvents(CardData card) {
        return gameData.fixedEvents().values().stream()
                .filter(event -> resolutionFor(event, card).isPresent())
                .toList();
    }

    public Optional<FixedEventData.Resolution> resolutionFor(FixedEventData event, CardData card) {
        return event.resolutions().stream()
                .filter(resolution -> resolution.accepts(card.decreeType(), card.grade()))
                .findFirst();
    }

    /** 이 게임에서 이 사건이 같은 종류·등급의 카드를 이미 깼는지 */
    public boolean alreadyBroken(Games game, String eventId, CardData card) {
        return cardsRepository.findAllByGameAndStatusAndEventCode(game, CardStatus.USED, eventId).stream()
                .map(this::definition)
                .anyMatch(used -> used.decreeType() == card.decreeType() && used.grade() == card.grade());
    }

    /** 이 카드의 대상이 될 수 있는 인물 */
    public List<Characters> eligibleTargets(CardData card, GameState state) {
        return state.characters().values().stream()
                .filter(character -> targetProblem(card, character).isEmpty())
                .toList();
    }

    /** 성공 확률(%). 판정이 없는 사건이면 null. 수행 인물이 없으면 책임자가 직접 처리한다. */
    public Integer chanceFor(FixedEventData.Resolution resolution, Characters executor) {
        CheckData check = resolution.check();
        if (check == null) {
            return null;
        }
        int stat = executor == null ? GameRules.PLAYER_BASE_STAT : executor.getStats().getOrDefault(check.stat(), 0);
        return GameRules.successChance(stat, check.difficulty());
    }

    public boolean canExecute(Characters executor) {
        return executorProblem(executor, null).isEmpty();
    }

    /** 대상으로 삼을 수 없는 이유. 대표(총재)는 명령을 거부할 수 있으므로 대상이 될 수 없다. */
    private Optional<String> targetProblem(CardData card, Characters target) {
        if (target.getStatus() != CharacterStatus.ACTIVE) {
            return Optional.of(name(target) + "은(는) 이미 공사를 떠났습니다.");
        }
        if (target.getPosition() == Position.PRESIDENT) {
            return Optional.of("총재에게는 명령을 쓸 수 없습니다.");
        }
        if (!GameRules.canTarget(card.grade(), target.getGrade())) {
            return Optional.of("%s의 등급(%s)이 카드 등급(%s)보다 낮습니다."
                    .formatted(name(target), target.getGrade().getLabel(), card.grade().getLabel()));
        }
        return Optional.empty();
    }

    private Optional<String> executorProblem(Characters executor, Characters target) {
        if (executor.getStatus() != CharacterStatus.ACTIVE) {
            return Optional.of(name(executor) + "은(는) 이미 공사를 떠났습니다.");
        }
        if (executor.getPosition() == Position.PRESIDENT) {
            return Optional.of("총재에게 수행을 맡길 수 없습니다.");
        }
        if (executor == target) {
            return Optional.of("명령의 대상에게 수행을 맡길 수 없습니다.");
        }
        return Optional.empty();
    }

    // ---------------------------------------------------------------- 내부

    private Check roll(FixedEventData.Resolution resolution, Characters executor) {
        Integer chance = chanceFor(resolution, executor);
        if (chance == null) {
            return new Check(true, null, null);
        }
        int roll = dice.rollPercent();
        return new Check(roll <= chance, chance, roll);
    }

    private String summary(FixedEventData event, CardData card, FixedEventData.Resolution resolution,
                           Characters target, Characters executor, Check check, boolean consumed) {
        StringBuilder text = new StringBuilder("[%s] %s 명령으로 %s에게 '%s'"
                .formatted(event.name(), label(card), name(target), resolution.text()));
        if (executor != null) {
            text.append(" (수행: ").append(name(executor)).append(')');
        }
        if (check.chance() == null) {
            text.append(" — 이행");
        } else {
            text.append(" — %s (성공 확률 %d%%)".formatted(check.success() ? "성공" : "실패", check.chance()));
        }
        if (!consumed) {
            text.append(". 이 사건에서 같은 명령을 이미 이행한 적이 있어 카드는 소모되지 않았다");
        }
        return text.toString();
    }

    private void log(Games game, String eventCode, String cardCode, Characters actor, String summary) {
        eventsRepository.save(Events.builder()
                .game(game)
                .eventCode(eventCode)
                .status(EventStatus.OCCURRED)
                .turn(game.getTurn())
                .sourceCardCode(cardCode)
                .actor(actor)
                .summary(summary)
                .build());
    }

    private Characters findCharacter(GameState state, String characterId) {
        Characters character = state.characters().get(characterId);
        if (character == null) {
            throw new ResourceNotFoundException("인물을 찾을 수 없습니다: " + characterId);
        }
        return character;
    }

    private String name(Characters character) {
        return gameData.characters().get(character.getCharacterCode()).name();
    }

    private static String label(CardData card) {
        return card.name() + "·" + card.grade().getLabel();
    }

    private static BusinessException rule(String message) {
        return new BusinessException(ErrorCode.GAME_RULE_VIOLATION, message);
    }

    private record Check(boolean success, Integer chance, Integer roll) {
    }
}
