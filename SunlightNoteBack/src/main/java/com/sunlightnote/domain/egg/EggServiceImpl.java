package com.sunlightnote.domain.egg;

import com.sunlightnote.domain.character.CharacterDao;
import com.sunlightnote.domain.character.CharacterModel;
import com.sunlightnote.domain.dailylog.DailyLogDao;
import com.sunlightnote.domain.dailylog.DailyLogModel;
import com.sunlightnote.domain.dailymeal.food.DailyMealFoodDao;
import com.sunlightnote.domain.dailymeal.food.DailyMealFoodModel;
import com.sunlightnote.domain.dailymeal.meal.DailyMealDao;
import com.sunlightnote.domain.dailymeal.meal.DailyMealModel;
import com.sunlightnote.domain.usercharacter.UserCharacterDao;
import com.sunlightnote.domain.usercharacter.UserCharacterModel;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class EggServiceImpl implements EggService {

    private final EggDao eggDao;
    private final DailyLogDao dailyLogDao;
    private final DailyMealDao dailyMealDao;
    private final DailyMealFoodDao dailyMealFoodDao;
    private final CharacterDao characterDao;
    private final UserCharacterDao userCharacterDao;
    // private final ,m k,za m78ㄴ 7ㅈm87;ㅜ즈ㅓㅈ호뷴

    public EggServiceImpl(EggDao eggDao, DailyLogDao dailyLogDao, DailyMealDao dailyMealDao,
            DailyMealFoodDao dailyMealFoodDao, CharacterDao characterDao, UserCharacterDao userCharacterDao) {
        this.eggDao = eggDao;
        this.dailyLogDao = dailyLogDao;
        this.dailyMealDao = dailyMealDao;
        this.dailyMealFoodDao = dailyMealFoodDao;
        this.characterDao = characterDao;
        this.userCharacterDao = userCharacterDao;
    }

    // 내 알 조회
    @Override
    public EggDto checkMyEgg(Long userId) {
        EggModel result = eggDao.selectMyEgg(userId);

        if (result == null) {
            return null;
        }

        EggDto eggDto = new EggDto();
        eggDto.id = result.id;
        eggDto.userId = result.userId;
        eggDto.eggId = result.eggId;
        eggDto.type = result.type;
        eggDto.requiredLoginDays = result.requiredLoginDays;
        eggDto.obtainedAt = result.obtainedAt;
        eggDto.hatchedYn = result.hatchedYn;
        eggDto.hatchedCharacterId = result.hatchedCharacterId;
        return eggDto;
    }

    // 데일리로그 완성도 체크 및 알 관련 처리(부화 또는 지급)
    @Override
    public int checkEgg(Long userId) {

        // 1. 7일 확인
        List<DailyLogModel> sevenList = dailyLogDao.findTop7ByUserIdAndDailyAnalysisFalse(userId);
        System.out.println("findTop7ByUserIdAndDailyAnalysisFalse 결과: " + sevenList);
        System.out.println("sevenList 크기: " + sevenList.size());

        if (sevenList.size() < 7) {
            return 0; // 7일치가 안됨
        }

        // 2. 7일 모두 작성 완료로 업데이트
        List<Long> ids = new ArrayList<>();
        for (DailyLogModel day : sevenList) {
            ids.add(day.getId());
        }
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("ids 리스트가 비어 있습니다.");
        }
        dailyLogDao.updateDailyAnalysisStatus(ids, true);

        System.out.println("ids: " + ids);
        EggModel result = eggDao.selectMyEgg(userId);
        // 3. 알 부화 처리
        if (result.hatchedYn == 'N') {
            eggDao.updateEggStatus(result);
            // id 기반으로 캐릭터를 찾고
            Long characterId = result.hatchedCharacterId;
            CharacterModel targetCharacter = characterDao.selectCharacterById(characterId);

            // usercharacter에 추가
            UserCharacterModel newUserCharacter = new UserCharacterModel();
            newUserCharacter.setUserId(userId);
            newUserCharacter.setCharacterId(characterId);
            newUserCharacter.setCharacterType(targetCharacter.getType());
            int check = userCharacterDao.insertUserCharacter(newUserCharacter);
            // 1이면 잘 작동, 0이면 실패
            return 1;
        }
        // 4. 알 지급 처리
        else {
            int sleepTime = 0;
            int waterIntake = 0;
            int walkTime = 0;
            int carbsIntake = 0;
            int proteinIntake = 0;
            int fatIntake = 0;
            boolean sleepTooMuch = false;
            boolean waterNotEnough = false;
            boolean walkNotEnough = false;

            for (DailyLogModel dailyLog : sevenList) {
                // 2-1. result로 받아온 list에서 결과 하나씩 뽑아서 한 주 값으로 점수 합산

                sleepTime += dailyLog.getSleepMinutes();
                if (dailyLog.getSleepMinutes() >= 600)
                    sleepTooMuch = true;
                waterIntake += dailyLog.getWaterIntakeCup();
                if (dailyLog.getWaterIntakeCup() <= 5)
                    waterNotEnough = true;
                walkTime += dailyLog.getTotalWalkMinutes();
                if (dailyLog.getTotalWalkMinutes() < 0)
                    walkNotEnough = true;
                // 2-2. meal에서 값 빼오기
                LocalDate today = dailyLog.getDate();
                /// 여기서부터 meal 데이터 가져와서 진행/////////////////
                List<DailyMealModel> dailyMeals = dailyMealDao
                        .selectByDailyLogId(dailyLogDao.findByUserIdAndDate(userId, dailyLog.getDate()).getId());
                for (DailyMealModel meal : dailyMeals) {
                    Long dailyMealId = meal.getId();
                    List<DailyMealFoodModel> foods = dailyMealFoodDao.selectByDailyMealId(dailyMealId);
                    for (DailyMealFoodModel food : foods) {
                        carbsIntake += food.getCarbs();
                        proteinIntake += food.getPro();
                        fatIntake += food.getFat();
                    }
                }
            }
            // 3-1. 각 항목별 점수 계산
            int sleepScore = calculateSleepScore(sleepTime, sleepTooMuch);
            int waterScore = calculateWaterScore(waterIntake, waterNotEnough);
            int walkScore = calculateWalkScore(walkTime, walkNotEnough);
            int mealScore = calculateMealScore(carbsIntake, proteinIntake, fatIntake);
            // 3-2. top 점수 계산
            List<ScoreType> scoreTypes = new ArrayList<>();
            scoreTypes.add(new ScoreType(sleepScore, "wind"));
            scoreTypes.add(new ScoreType(waterScore, "water"));
            scoreTypes.add(new ScoreType(walkScore, "grass"));
            scoreTypes.add(new ScoreType(mealScore, "earth"));
            scoreTypes.sort((a, b) -> b.score - a.score);
            // 4. 지금될 알 타입 선정
            String eggType = determineEggType(userId, scoreTypes);
            // 선정된 타입 알 아이디
            Long eggId = eggDao.selectEggIdByType(eggType);

            // 지금할 캐릭터 선정
            Long characterId = determineCharacter(userId, eggType);

            // 5. 알 지급 처리
            EggModel newEgg = new EggModel();
            newEgg.userId = userId;
            newEgg.type = eggType;
            newEgg.eggId = eggId;
            newEgg.requiredLoginDays = 7;
            newEgg.hatchedCharacterId = characterId;
            int log = eggDao.insertEgg(newEgg);
            System.out.println("알 지급 로그: " + log);
            // 1이면 잘 작동, 0이면 실패
            return 2;
        }
    }

    @Override
    public String giveEggBySurvey(Long userId, int mealCount, int sleepCount, int walkCount, int waterCount) {
        // 이미 알이 있는지 확인 (중복 지급 방지)
        EggModel existingEgg = eggDao.selectMyEgg(userId);
        if (existingEgg != null) {
            return existingEgg.getType();
        }
        int sleepScore = calculateSleepScore(sleepCount * 60 * 7, false);
        int waterScore = calculateWaterScore(waterCount * 7, false);
        int walkScore = calculateWalkScore(walkCount * 7, false);
        int mealScore;
        if (mealCount == 4)
            mealScore = 80;
        else
            mealScore = mealCount * 30;

        System.out.println("점수 :" + sleepScore + " " + waterScore + " " + walkScore + " " + mealScore);
        // top 점수 계산
        List<ScoreType> scoreTypes = new ArrayList<>();
        scoreTypes.add(new ScoreType(sleepScore, "wind"));
        scoreTypes.add(new ScoreType(waterScore, "water"));
        scoreTypes.add(new ScoreType(walkScore, "grass"));
        scoreTypes.add(new ScoreType(mealScore, "earth"));
        scoreTypes.sort((a, b) -> b.score - a.score);

        // 지금될 알 타입 선정
        String eggType = determineEggType(userId, scoreTypes);
        // 선정된 타입 알 아이디
        Long eggId = eggDao.selectEggIdByType(eggType);

        // 지금할 캐릭터 선정
        Long characterId = determineCharacter(userId, eggType);

        // 5. 알 지급 처리
        EggModel newEgg = new EggModel();
        newEgg.userId = userId;
        newEgg.type = eggType;
        newEgg.eggId = eggId;
        newEgg.requiredLoginDays = 7;
        newEgg.hatchedCharacterId = characterId;
        int log = eggDao.insertEgg(newEgg);
        System.out.println("알 지급 로그: " + log);
        // 1이면 잘 작동, 0이면 실패
        return eggType;
    }

    @Override
    public int directlyHatch(Long userId) {
        // 알 부화처리
        EggModel myEgg = eggDao.selectMyEgg(userId);
        if (myEgg == null) {
            return 0; // 알이 없음
        }
        eggDao.updateEggStatus(myEgg);

        // id 기반으로 캐릭터를 찾고
        Long characterId = myEgg.hatchedCharacterId;
        CharacterModel targetCharacter = characterDao.selectCharacterById(characterId);

        // usercharacter에 추가
        UserCharacterModel newUserCharacter = new UserCharacterModel();
        newUserCharacter.setUserId(userId);
        newUserCharacter.setCharacterId(characterId);
        newUserCharacter.setCharacterType(targetCharacter.getType());
        newUserCharacter.setIsMain(true);
        int reault = userCharacterDao.insertFirstUserCharacter(newUserCharacter);
        // 1이면 잘 작동, 0이면 실패
        return reault;
    }

    /// 메서드 모음////////////
    // 수면 점수
    private int calculateSleepScore(int sleepTime, boolean sleepTooMuch) {
        int sleepScore = 0;
        int avg = sleepTime / 7;

        if (!sleepTooMuch) {
            if (avg >= 420 && avg <= 480) {
                sleepScore = 100;
            } else if (avg >= 360 && avg <= 540) {
                sleepScore = 80;
            } else if (avg >= 300 && avg <= 600) {
                sleepScore = 60;
            } else {
                sleepScore = 40;
            }
        } else {
            sleepScore = 60;
        }
        return sleepScore;
    }

    private int calculateWaterScore(int waterTime, boolean waterNotEnough) {
        int waterScore = 0;
        int avg = waterTime / 7;

        if (!waterNotEnough) {
            if (avg >= 6 && avg <= 10) {
                waterScore = 100;
            } else if (avg >= 5 && avg <= 12) {
                waterScore = 80;
            } else if (avg >= 4 && avg <= 14) {
                waterScore = 60;
            } else {
                waterScore = 40;
            }
        } else {
            waterScore = 60;
        }
        return waterScore;
    }

    private int calculateWalkScore(int walkTime, boolean walkNotEnough) {
        int walkScore = 0;
        int avg = walkTime / 7;

        if (!walkNotEnough) {
            if (avg >= 60) {
                walkScore = 100;
            } else if (avg >= 40) {
                walkScore = 80;
            } else if (avg >= 20) {
                walkScore = 60;
            } else {
                walkScore = 40;
            }
        } else {
            walkScore = 60;
        }
        return walkScore;
    }

    // 식사 점수 계산 메서드
    private int calculateMealScore(int carb, int pro, int fat) {

        int total = carb + pro + fat;
        if (total == 0)
            return 0;

        double rCarb = carb * 1.0 / total;
        double rPro = pro * 1.0 / total;
        double rFat = fat * 1.0 / total;

        // (1) 비율 점수: 3개 비율의 편차가 작을수록 높은 점수
        double avg = (rCarb + rPro + rFat) / 3;
        double variance = Math.abs(rCarb - avg) +
                Math.abs(rPro - avg) +
                Math.abs(rFat - avg);

        int ratioScore = (int) (50 - variance * 100); // 편차가 클수록 감점
        if (ratioScore < 0)
            ratioScore = 0;

        // (2) 총량 안정성 점수
        int avgDaily = total / 7;
        int amountScore;
        if (avgDaily >= 300 && avgDaily <= 500)
            amountScore = 50;
        else if (avgDaily >= 200 && avgDaily <= 600)
            amountScore = 35;
        else
            amountScore = 20;

        return ratioScore + amountScore;
    }

    // 알 타입 결정 메서드 및 부화할 캐릭터 지정
    public String determineEggType(Long userId, List<ScoreType> list) {
        // list 0: 1등, 1: 2등, 2: 3등, 3: 4등

        // 내 캐릭터 조회 후 타입 결정 로직 구현
        List<String> userCharacterTypeList = userCharacterDao.selectMyCharacterTypeByUserId(userId);

        int one = 0;
        int two = 0;
        int three = 0;
        int four = 0;

        for (String type : userCharacterTypeList) {
            if (type.equals(list.get(0).type))
                one++;
            if (type.equals(list.get(1).type))
                two++;
            if (type.equals(list.get(2).type))
                three++;
            if (type.equals(list.get(3).type))
                four++;
        }

        /// TODO: 우리 설정한 캐릭터 개수 통일해야해!~ //////
        if (one < 4)
            return list.get(0).type;
        else if (two < 4)
            return list.get(1).type;
        else if (three < 4)
            return list.get(2).type;
        else
            return list.get(3).type;

    }

    public Long determineCharacter(Long userId, String type) {
        // 해당 타입의 전체 캐릭터 리스트의 아이디를 가져오고
        List<Long> characterIdByType = characterDao.selectCharacterIdByType(type);
        // 내가 보유한 리스트를 불러온 뒤
        List<Long> myCharacterIdList = userCharacterDao.selectMyCharacterUserIdByType(userId, type);
        // 남은 항목 중에서 랜덤으로 선택
        characterIdByType.removeAll(myCharacterIdList);

        System.out.println("여기 " + characterIdByType);

        if (characterIdByType.isEmpty()) {
            throw new IllegalStateException("해당 타입의 남은 캐릭터가 없습니다: " + type);
        }

        Random result = new Random();
        int idx = result.nextInt(characterIdByType.size());
        return characterIdByType.get(idx);
    }

    class ScoreType {
        int score;
        String type;

        public ScoreType(int score, String type) {
            this.score = score;
            this.type = type;
        }
    }
}

class ScoreType {
    int score;
    String type;

    public ScoreType(int score, String type) {
        this.score = score;
        this.type = type;
    }
}
