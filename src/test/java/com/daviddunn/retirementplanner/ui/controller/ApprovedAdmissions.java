package com.daviddunn.retirementplanner.ui.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest;
import static org.junit.jupiter.api.Assertions.*;

/** Reverse named differences only. The B2-D register remains independent of B2-E. */
final class ApprovedAdmissions {
    private static final ObjectMapper JSON = new ObjectMapper();
    static final Map<String, Transition> REGISTER = read(false);
    static final Map<String, Transition> FEDERAL = read(true);
    static final String ACCESS = "I02-MI-couplePrimaryDiesYoung";
    static final Map<String, Transition> FORWARD = readForward();
    static final Map<String, Transition> BOUNDED = boundedAdmissions();
    static final Map<String, Transition> DETAILED_A = detailedAdmissions();
    static final Map<String, Transition> DETAILED_B = sharedZeroAdmissions();
    static final Map<String, Transition> DETAILED_CA = Map.of(
            "I05-MI-reportedOwner", new Transition("STATE_2A_CA",
                    "922590b1506134aeaae30db9cc50137c20005d4af5bcd3aeb387efc7bd533cce",
                    "Spousal IRA RMD treatment unavailable (2033). A deceased-owned Traditional IRA requires certified retirement treatment. The selected inheritance route does not support this account family.",
                    "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                    "independent", "V4", "8", Map.of(
                    "evidence", "fc3a75a29ff0ff6b579b0535c1af719bfc666d944909e2ced332fa7f8e23b419",
                    "ledgerDigest", "62163d796d823fd5140bef9765ad81144d9d5bc048bf4c1e2e374756a93872a9",
                    "replay", "1cdf64aebb3d752035547a3cc0c7164d6a29ce83e7174aa2c043068b34d4624f")),
            "I05-MI-reportedBen", new Transition("STATE_2A_CA",
                    "80e1f529b78b466784220897554a26df53878b4d4831afae352bfa5ddb4c82ce",
                    "Spousal IRA RMD treatment unavailable (2033). A deceased-owned Traditional IRA requires certified retirement treatment. The selected inheritance route does not support this account family.",
                    "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                    "independent", "V4", "8", Map.of(
                    "evidence", "dab307d0af8e79805749be27a7b6e1014d69be7f9ff975072882437cb7eb9e48",
                    "ledgerDigest", "448038723a6ccbd5b7977331d086854b5b6dea40cc1e6f08a0e0f0c4f6ee3eab",
                    "replay", "4f449ae1d54a70cd44931369c7a4e9a4e16be143eaa8871325538dda2c715de7")),
            "I05-MI-all18Owner", new Transition("STATE_2A_CA",
                    "5bc3a7f0a5051c129243a772f38e260ddae4a007d4799f0ac4147dc00cc06640",
                    "Independent Michigan execution does not admit unclassified brokerage balances.",
                    "UnsupportedOperationException", "controlled execution/publication", "NIIT_SOURCE_LIMITATION",
                    "independent", "V4", "22", Map.of(
                    "evidence", "fe44e85bc93784d823a3797266eb65d4f298b30e46190f7fc5dbbff0249b6dd7",
                    "ledgerDigest", "438a13e6a8cbd0e2df46afe5709f7d3580f6b7b4af4aab32d006d0045cc89005",
                    "replay", "a6c1d85b9d1ecd7953a5be4b4e857625186808bd5dbab7d2da29116ef920af63")),
            "I05-MI-all18Ben", new Transition("STATE_2A_CA",
                    "be5d917d599b45974909eb9e1009c94eb6ba97ab45a757062bd064fcd0e2c8d4",
                    "Independent Michigan execution does not admit unclassified brokerage balances.",
                    "UnsupportedOperationException", "controlled execution/publication", "NIIT_SOURCE_LIMITATION",
                    "independent", "V4", "22", Map.of(
                    "evidence", "7c3937ec9ce1dea2db2ef015162f20de7858bd86d79f77cdfa0a03aacd141733",
                    "ledgerDigest", "b5a04e49f3c0cd2a4acd0837bc10e66aa8124cb8396748d2dc95173083bd10b3",
                    "replay", "1711c0945da059e364046ac86c71856b0abc564a54a73b5fc38c16465f6f7eae")),
            "I05-MI-product-SEP_IRA-PRIMARY", new Transition("STATE_2A_CA",
                    "ae59da55b09a19a32fc18d362e05a198d522aed5f7e0f6fd5d6c6d67af358852",
                    "SEP, SIMPLE and the expanded employer accounts require Basic mode with state and local income taxes OFF.",
                    "IllegalArgumentException", "controlled execution/publication", "TEMPORARY_RESTORATION_BLOCKER",
                    "independent", "V4", "1", Map.of(
                    "evidence", "ef194a31507da6d6b780cd601e67aa516e2955acc211043d5e30a3407ccce938",
                    "ledgerDigest", "3c05638c93d10e723bbe40f57205b271e042b4b770af5b2910b0f9ecba0b9109",
                    "replay", "a5c66ffc4ec7113480976cd42bb586f04fe46f3346ab7581e36c946ab66b9b8f")));

    static final Map<String, Transition> DETAILED_CB = Map.of(
            "I05-MI-couplePrimaryDiesYoung", directIra(2027, "8",
                    "923ae58d129ed8b81b8115f6d307f365a093cae9e24310c8f490f525e057a3ac",
                    "c19c11ae6f00795e70cd9e12c142c5dff8c670b6e0da1cdc2f832355915d5982",
                    "b0b9f4bf391642f53f3f658562fe5359080e2acabce5b2d0bd13b1f10822d77a",
                    "80da1ec8d2b2d4488b86d6592d6956205f1a327609ddaf306af479f53e25cd32"),
            "I05-MI-couplePrimaryDiesRmd", directIra(2035, "9",
                    "5dcde8d56713274625cf6c0cef5b26be2e2f6639cd7bab81e3eb192ab3f202ac",
                    "477610307e8c751f6eb6d0154f02613cd235e615162f46a9e68f0f1c51da2e66",
                    "82c2bab70341be1340d39de5a1186bb173e62ae8c70dd419a4d6dbb215f699a3",
                    "823a260665baf73c62db704ef7118e34697127ed1cfba5116bb9364ac6adb7cb"),
            "I05-MI-couplePrimaryDiesRmdBen", directIra(2035, "9",
                    "5df7d5986e9900be000488d3da05ed1d75027a106db3a3c496887b074c464608",
                    "083c8fc9c93e6cbd80c2bf4607068a27ad4a37ed91db2eca3d0bdaa081a6b359",
                    "658baea5c03bd9c588c89a5d474a087b6227f0b6f8bb3af1dbc527e5e6684c93",
                    "ecdea3b6b70e2665022e252ecabe52cd8293fba8b5659c6c2d3f5894c8777a4c"),
            "I05-MI-coupleSpouseDiesRmdBen", directIra(2035, "9",
                    "04aab1725457ef3a390e687566ad3c6178db16f4cf518db09d68a36e5acbdedb",
                    "464f9034e184776f7bcc12d4b449b2efa513aeed4222989d68695c196b44ea5b",
                    "5690e6efb1386039a08648ef1e5da729c6f2633d539a348cae31342bc71c3af4",
                    "f2c43a5c2adaf81e80257ab30ac153d7e067a86349720ea7e2d822e790114218"),
            "I05-MI-coupleSpouseDiesRmdPost", directIra(2036, "9",
                    "390aa581f0108e019a3d3da644346571942a0528fcc1b89594f1e11277842ed6",
                    "37142a8836885284fba091bbfef92aca5fd4519183755616ac7d465ae373ed43",
                    "64b207203faf321467db6795ad724879db9bd7c84d879adc77dddcffa7f4542f",
                    "aa2211afe47577c8ae8f3c296c0c702b9b2196d93534337fc8ac1e7657ace2db"));

    static final Map<String, Transition> DETAILED_D = Map.of(
            "I05-MI-couplePrimaryDiesCondDate", taxableBenefitAdmission(false,
                    "723d1cec1b53b2e7a1ee5afd0eb57e0154dc2dfabce0818face4f9741fd8ed39",
                    "61a59c5e43bd1fa561c11f7835d4fe051e90f54002729565d70eb59f75663686",
                    "7b22b43ca49ebfda1d37a1470645223b25b0fc42a42e63a87729c645c7751fc5",
                    "bebcda42d7562789a4888ddab0332925de4d9f6a0f5c93fd7497d0b23381ad86",
                    "bc02f0695db06cef727f02e19fda997d015db349209136486f5e6210303c7a00"),
            "I05-MI-couplePrimaryDiesCondDeath", taxableBenefitAdmission(false,
                    "b7e65c7eabecf2dc5dbafb4123328baaf39bacc35f106f1b208b7431cad1c42d",
                    "d35c769eb8680926151d84145b9a9b3b05e898b59c131d9757de49738ba25db4",
                    "8f7c9f913506f4d6a0f272d994927ff458e09e2fef5f02745a0ecb8fdafa8cf7",
                    "2997d8a3acf98369b13c94aefdee341f3c59d75caf9d639bc608374685141713",
                    "4fd3cf5e4a7a8534d8f27948109d5e67604f652b74c9689df61d78b89eb6224d"),
            "I05-MI-coupleSpouseDiesCondDeathLump", taxableBenefitAdmission(false,
                    "04b351367da81b9df69098022f9fd2b77bd62f0972f9af140cae0afb8d2262f9",
                    "d7f359301d95180aad0596269bdd21c97d3680f46763cfb4ac4d357e113defbd",
                    "08d297c745f3c3ff28a5713866e7826901ea02837f6817f9b412fa137531009d",
                    "19c28baa91468e3fadb011b1d2d16996c898a63d8b1939abc4f58e43f2739d9f",
                    "0c320e78d9838c3e8eb73b05ec1ee13456754112504ab3026335e3eee81c3dac"),
            "I05-MI-couplePrimaryDiesFullSchedOwner", taxableBenefitAdmission(true,
                    "e87de1be3e3fe08087610f15574208094efbb1adc9660def553b1630038daa8e",
                    "2d6706117845aa781948797b3b7b47dfbf2281e1ee5009ab4f3b49ebc069c289",
                    "1ec710ad478e2a90430989820edcfecc034d6b474ee0a445d9c6d5dcba93ecf3",
                    "aeeeeacb8fa25140a1acbbc2ecacb6763d5417d7e74ad52358c1baf80aeb0693",
                    "716b3f50aee9c4d8de8bf96dd2c5030b8e12f4cb3604ebac7dabddc770f6c064"),
            "I05-MI-coupleSpouseDiesFullSchedBen", taxableBenefitAdmission(true,
                    "3b468ec8a19123dd0ab6665f4f188bc30db074224c6ffaf862a390b7098b3fe1",
                    "7318c93fa205c132275ab488c70b50f5394fb4a8dc37bb3788f5663b5901a95f",
                    "70a9134f8d6dc6e43168509cbbc40d0d10f908925d2265b9dbd50c9db96865d5",
                    "ff5f77a67c2c8882ab559912d7069952a8f29ad16ce869acf3da0940fc3271fb",
                    "c55c701880f838e3dd7a802f7619d11fe5700f7ad14742fe581bcbd34fc7f4a7"));

    private static Transition taxableBenefitAdmission(boolean mixed, String fingerprint, String input,
            String evidence, String ledger, String replay) {
        return new Transition("STATE_2A_D", fingerprint,
                mixed ? "Independent Michigan execution does not admit unclassified brokerage balances."
                        : "Spousal IRA RMD treatment unavailable (2027). Federal Traditional IRA succession is supported, but the selected state tax integration is unavailable.",
                mixed ? "UnsupportedOperationException" : "SpousalIraRmdUnavailable", "controlled execution/publication",
                mixed ? "NIIT_SOURCE_LIMITATION" : "ARCHITECTURAL_ADMISSION_COUPLING",
                "independent", "V4", mixed ? "22" : "8", Map.of("inputDigest", input, "evidence", evidence,
                        "ledgerDigest", ledger, "replay", replay));
    }

    static final Map<String, Transition> DETAILED_CD2 = Map.of(
            "I05-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner", originalRothAdmission(true,
                    "fc570ba71441a1f7c1969633eb87ed46d9b40d82b9166520c6843d3a8bee8635",
                    "7c426294a411fc848ecf505263b1d586b6ec1bf96520e5c4fa80390b9bb9da05",
                    "ab20c86bbb465c3617fa761b582774c78418eefdb0b1c88caeb110ff19c2dba1",
                    "23785ecd4ef1e80e98f95d498856873734c3eaf85a61a0e68474bc7e011a2da0",
                    "37c8705a3e2a1631dd1d15936c1f5c3ebdd81a74afe0ff06c3b94abd1deca09b"),
            "I05-MI-couplePrimaryDiesFullNoBenefitSchedOwner", originalRothAdmission(true,
                    "a64562a4f2c3c014612c767ce199a3089c3ba33b8dd20d73fc1b9b24d28a6198",
                    "4322a28be2705c3fad7ae127743179f81f11be27093528c7e81abfa6873781ad",
                    "bc581fc447a5df77b779d351faa47d24b2c488f56fc85894ffd97bf72cd27766",
                    "aeeeeacb8fa25140a1acbbc2ecacb6763d5417d7e74ad52358c1baf80aeb0693",
                    "6df98017ae91eada773c2df3724dd3f9dc52789e5d2271ea67b6941f33f04cf4"),
            "I05-MI-couplePrimaryDiesRmdConvertSched", originalRothAdmission(false,
                    "177dfbed085da44155cb190cd3e496d885527010df493ee20d83358a2d4ac5a6",
                    "ed065335d7896acba6558d8cc05cab04593ba4574c647efe1a2180ebb4b47881",
                    "ce0faeae2a56b55f02a411b94580bd675f9e2d45ddfbbf22a1b2dd11145b5bc1",
                    "f9d961c8f7672fbeb92693eaee09f3a92a384d761e441021303833d2f196ef77",
                    "764b10274eeb9cd1f418407dbb289e12b44125307ad64a9336f2e5a2ee6e877a"),
            "I05-MI-couplePrimaryDiesRmdConvertSchedBen", originalRothAdmission(false,
                    "b125e46a38585601f592c5f908e3ea05e0688bea7db38b112cb89e84a8983b0a",
                    "f2e07f777e1bbbfd5f012d7c7772aa69e87eed0a8a65c10bb56f599f16212f41",
                    "d3fb1cdbf0a7fd0c051c967baf849d9f8f99ff0c083f3af1341f2ec6bedbd7d2",
                    "ca9902d98f761fea9ae2e15dae072d7b9a81cb2019bde63f90c8ba11bd5b087e",
                    "c060209984c2712d586938259c7f10d0f51818a0c09b55a0e5a89a8fde7cda07"),
            "I05-MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen", originalRothAdmission(true,
                    "b96dd2f5e10f87df6e9e43f8d28e86a114f9724cec8958ff294d39085789d6f4",
                    "2cadbe1fc30f0df0b87d8eb79b440d3ce8abb25ee5f60a054b0432fb3bc2e85c",
                    "779201ab74155431fd1662ab9b2ff96325860f9b650c885d7f838393f1f4722a",
                    "8dd50dea7447bf2c21edfa13c18f54081a401a6373f3973b1e87d12c360bf34c",
                    "8a95606c796af6ae4bc2abc0baa5c6052f64986972a7d1a85a216a9dbc2820ea"),
            "I05-MI-coupleSpouseDiesFullNoBenefitSchedBen", originalRothAdmission(true,
                    "95d64d0298fefd53d2b0adbe2a48d8eced3281c5af10487f45c1f0578e1069d8",
                    "9b503fce807f145178b6cab0bf122cc58dd5fb70e2c15f49d2a3ac98ec9f22c7",
                    "8e611062ebe23fdc06beafd8846f42b6039168103669d09da0beecd396758623",
                    "ff5f77a67c2c8882ab559912d7069952a8f29ad16ce869acf3da0940fc3271fb",
                    "ffbb3f950aeff13aab749961807f5cfe53d2f085d7793618781d8120b8d32be3"),
            "I05-MI-coupleSpouseDiesRmdConvertSched", originalRothAdmission(false,
                    "447eed16df06ebe2bad99f08bbf882f4df76ae6761d636c0c23a8d0b37eb06a4",
                    "871d79f580d373f3bf18e4224c3cad74df81431868d6010dc3a958d6828e0de1",
                    "a1a61e44314ea5ac18deb116d0c8d6cd46b34e4df6f25d831f9271c12790856e",
                    "b90a0b9458a566fabcd5a54832d6117e2d8289a18c7d5a54b3a6d64ba9deee10",
                    "5e05f4c728e9f39d3f331957f1e56e86c4f1334d3c06ea400d67f8fd56c59084"),
            "I05-MI-coupleSpouseDiesRmdConvertSchedBen", originalRothAdmission(false,
                    "60bd84624bffe1881017c7460a1f8c7933ccec8ca9f3c5be60dde3a5061fabd9",
                    "66e6d65fb2d71f5cd9e1c35f2798a450b87b10b158f6964b38a3c73f5e51f339",
                    "419d5b772985f62a511624834eaa88b1630b02cc57bd76160ed8895c88a1a503",
                    "adee78f14da2dc88fcfecc9a737894996cc67c7be38cb14d95db32b2e7720e2b",
                    "94f78ff29052198e1ae87b115d94758584d0613ce8326d80d530c5964e4383cb"));

    private static Transition originalRothAdmission(boolean mixed, String fingerprint, String input,
            String evidence, String ledger, String replay) {
        return new Transition("STATE_2A_CD2", fingerprint,
                mixed ? "Independent Michigan execution does not admit unclassified brokerage balances."
                        : "Spousal IRA RMD treatment unavailable (2035). A deceased-owned Traditional IRA requires certified retirement treatment. The selected inheritance route does not support this account family.",
                mixed ? "UnsupportedOperationException" : "SpousalIraRmdUnavailable", "controlled execution/publication",
                mixed ? "NIIT_SOURCE_LIMITATION" : "ARCHITECTURAL_ADMISSION_COUPLING",
                "independent", "V4", "22", Map.of("inputDigest", input, "evidence", evidence,
                        "ledgerDigest", ledger, "replay", replay));
    }

    static final Map<String, Transition> DETAILED_CD1 = Map.of(
            "I05-MI-scheduledOwner", new Transition("STATE_2A_CD1",
                    "9fc3040dd249320e569809e543e05d41acc1d8a01e8170542256196bbda209bb",
                    "Spousal IRA RMD treatment unavailable (2040). A deceased-owned Traditional IRA requires certified retirement treatment. The selected inheritance route does not support this account family.",
                    "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                    "independent", "V4", "9", Map.of(
                    "inputDigest", "50e4f6c1921c10accd99a3e76c3095b6f6e6433eab4c17644855d48fd9f438d4",
                    "evidence", "d6d7b2de81f074b50cac056c40b15ef366c905974e5c940c60e5f99542991af2",
                    "ledgerDigest", "747527e81b129d20677f741f59ea25fc5643991ad8428472271fa82d0a668137",
                    "replay", "9edc65120962a783aa4d78d3bc53ae05bcc7915524f242270d741f1b2e2bf859")),
            "I05-MI-scheduledBen", new Transition("STATE_2A_CD1",
                    "973080f2ef3913be91902f1ca1e6d12433fc81f91e088ec0d8ed745682b09a0a",
                    "Spousal IRA RMD treatment unavailable (2040). A deceased-owned Traditional IRA requires certified retirement treatment. The selected inheritance route does not support this account family.",
                    "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                    "independent", "V4", "9", Map.of(
                    "inputDigest", "2bbba833df2b9f9b3018565fca6edbb09d2f1dda462411e06fad0387409cbc7b",
                    "evidence", "b91e3c71f9bf0814f37be3f296770fedd77c303f990506786b55e7692fa54e5f",
                    "ledgerDigest", "28f7963f6df57b0e1da8df5d8aabb4c3aee57db9dbb90d93c25d1ace828a7e4d",
                    "replay", "8dfbd817900d2e5e508c249fabcdf17a2d415a381be218f8ecc76231e9a040db")));

    static final Map<String, Transition> DETAILED_CC = Map.of(
            "I05-MI-couplePrimaryDiesPension", new Transition("STATE_2A_CC",
                    "12d52e97cc92412dca1d95132edee9a20568dc27f629d2cda261d9ce94374a85",
                    "Spousal IRA RMD treatment unavailable (2027). Federal Traditional IRA succession is supported, but the selected state tax integration is unavailable.",
                    "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                    "independent", "V4", "8", Map.of(
                    "evidence", "27d9b16fdcd19be3b41383d33c41df8b75f5e14e5b4ef3d5f65eb9a3e62f3b8f",
                    "ledgerDigest", "9bde6cbc41e5c98b12f6892aaf1dcc74ac9c4a7b0defce3ed72f9dfb147a423e",
                    "replay", "be6e08a66130838784a41d80855abd7554b8971f3bdab22e0efd8655cad40fae")),
            "I05-MI-couplePrimaryDiesPensionSurv", new Transition("STATE_2A_CC",
                    "a7d1a9efb82f89a9e0a52b95696733e37c2e47e4b7cab0f3a06cacbb02ae92cd",
                    "Spousal IRA RMD treatment unavailable (2027). Federal Traditional IRA succession is supported, but the selected state tax integration is unavailable.",
                    "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                    "independent", "V4", "8", Map.of(
                    "evidence", "c4072ca0f7a811bf7e32e8a7610ed8eef5ce62c46a98ed7dd3211ad1c12ecbe2",
                    "ledgerDigest", "d0ddee5317b333d96efd22fe7f3e7f5c607d3c492ac6b1b0a392151312879588",
                    "replay", "7497540350738dd16c58a84c1dc0d7a0bdee14fc96db57b791af9f3851d29ea7")),
            "I05-MI-coupleSpouseDiesBothPensionSurv", new Transition("STATE_2A_CC",
                    "12559bcf76a77faab6b63e6bf9ca736be5d0736c50dd8388563006a720a81257",
                    "Spousal IRA RMD treatment unavailable (2027). Federal Traditional IRA succession is supported, but the selected state tax integration is unavailable.",
                    "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                    "independent", "V4", "8", Map.of(
                    "evidence", "bf47d931e845dd43e2f0086207571507bbc15722c1e47df5fc3ce758348a77d8",
                    "ledgerDigest", "e1e3a93b1e33b2ed20cb72054dfb0eb9bce70a9032c7f3441624b2936a458ce9",
                    "replay", "735640ba5b74b6845cc16eea86966c23684fc3d425f5274180dd197a1a17fe61")),
            "I05-MI-couplePrimaryDiesCondLife", new Transition("STATE_2A_CC",
                    "8adec3e9408ea6287e3b20450cf034c113a7878a87c0aa22b1297749f833dac3",
                    "Spousal IRA RMD treatment unavailable (2027). Federal Traditional IRA succession is supported, but the selected state tax integration is unavailable.",
                    "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                    "independent", "V4", "8", Map.of(
                    "evidence", "28a15b5cbbe4b0ed2e0ce50e46437cbe07939a327715785e2f9e087d8016623d",
                    "ledgerDigest", "dc62b719b2a3d8de764d7d8a610af968dc992ab4008c16ba4cdc67e6941b4596",
                    "replay", "c4898f04207e314742e2e75143b5ed32fc99965e89c3b312b30de64449a9cbc2")),
            "I05-MI-couplePrimaryDiesBroker", new Transition("STATE_2A_CC",
                    "fff3b112235e5796e8f74708448888d4ef0236c5713e3040d7a117d2142ad370",
                    "Independent Michigan execution does not admit unclassified brokerage balances.",
                    "UnsupportedOperationException", "controlled execution/publication", "NIIT_SOURCE_LIMITATION",
                    "independent", "V4", "8", Map.of(
                    "evidence", "9bf604acd92a9f6edb78ad16c51ebf817b969a278aeda1f550745ae930351793",
                    "ledgerDigest", "678201a9a7fae0b8d61ba5e09f97800d98e49f406ae1f4ac565afd629a59391c",
                    "replay", "cf27fb85b37c50019c8673d7edf4283df846c502665b9bdc7b7a7a188e6c3078")));

    private static Transition directIra(int deathYear, String schema, String fingerprint, String evidence,
            String ledger, String replay) {
        return new Transition("STATE_2A_CB", fingerprint,
                "Spousal IRA RMD treatment unavailable (" + deathYear + "). Federal Traditional IRA succession is supported, "
                        + "but the selected state tax integration is unavailable.",
                "SpousalIraRmdUnavailable", "controlled execution/publication", "ARCHITECTURAL_ADMISSION_COUPLING",
                "independent", "V4", schema, Map.of("evidence", evidence, "ledgerDigest", ledger, "replay", replay));
    }

    // Group A refusal fingerprints and B2-G Florida L01 ledger controls. Only these three are permanent.
    private static Map<String, Transition> sharedZeroAdmissions() {
        var result = new LinkedHashMap<String, Transition>();
        var fingerprints = Map.of(
                "I05-FL-positive", "f248e51135ba55ce467d23b0ed639f342627a3ef886c9107c92604a05d83712a",
                "I05-FL-positiveBelow", "fa09d38c5a03af220db08c79885371bb57c1ca811ab86fa31077e1bf6f2fc209",
                "I05-FL-positivePension", "d99cbef61cb9a8d0cb81bce73a190bd22ccee9c511ef92c13e80af891e472da6");
        try (var inventory = Files.lines(Path.of("docs", "STATE-RESTORE-1-PROPOSED-ADMISSION-TRANSITION-INVENTORY.csv"))) {
            inventory.skip(1).map(ApprovedAdmissions::fields)
                    .filter(r -> r.get(0).equals("B") && r.get(1).equals("T05")).forEach(r -> {
                var id = r.get(3);
                assertEquals("EXPECTED_REFUSAL", r.get(5));
                assertEquals(id.replace("I05", "I01"), r.get(8));
                var prior = floridaControl(r.get(8));
                assertEquals(prior.get(16), prior.get(46));
                assertNull(result.put(id, new Transition("STATE_2A_B", fingerprints.get(id), r.get(16),
                        "UnsupportedOperationException", "independent admission", "STATE_SPECIFIC_SCOPE_LIMITATION",
                        "independent", "V4", "1", Map.of("ledgerDigest", prior.get(16),
                        "stamp", "INDEPENDENT_FL_DETAILED_NIIT_OFF_V1"))));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        assertEquals(fingerprints.keySet(), result.keySet());
        return Map.copyOf(result);
    }

    static List<String> floridaControl(String id) {
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv"))) {
            return lines.skip(1).map(ApprovedAdmissions::fields)
                    .filter(r -> r.get(18).equals(id) && r.getFirst().equals(id.replace("I01", "L01")))
                    .findFirst().orElseThrow();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    // Intersect the owner's exact subset with the original B2-G input and ledger oracles.
    private static Map<String, Transition> detailedAdmissions() {
        var result = new LinkedHashMap<String, Transition>();
        var controls = new HashMap<String, List<String>>();
        try (var proposals = Files.lines(Path.of("TAX-CONFIG-B2-G-PROPOSED-ADMISSION-TRANSITIONS.csv"));
             var inventory = Files.lines(Path.of("docs", "STATE-RESTORE-1-PROPOSED-ADMISSION-TRANSITION-INVENTORY.csv"))) {
            proposals.skip(1).map(ApprovedAdmissions::fields).filter(r -> r.get(6).equals("T05"))
                    .forEach(r -> assertNull(controls.put(r.get(18), r)));
            inventory.skip(1).map(ApprovedAdmissions::fields)
                    .filter(r -> r.get(0).equals("A") && r.get(1).equals("T05")).forEach(r -> {
                var id = r.get(3);
                var prior = Objects.requireNonNull(controls.remove(id), id);
                assertEquals("I05-" + r.get(2) + "-single", id);
                assertEquals("EXPECTED_REFUSAL", r.get(5));
                assertEquals(prior.get(0), r.get(11), id);
                assertEquals(prior.get(1), r.get(15), id);
                assertEquals(prior.get(19), r.get(14), id);
                assertEquals(prior.get(27), r.get(16), id);
                assertEquals("1", r.get(13), id);
                assertNull(result.put(id, new Transition("STATE_2A", r.get(14), r.get(16), prior.get(26),
                        prior.get(24), "STATE_SPECIFIC_SCOPE_LIMITATION", "independent", "V4", "1",
                        Map.of("planDigest", prior.get(20), "ledgerDigest", currentLedger(prior),
                                "stamp", "INDEPENDENT_" + r.get(2) + "_DETAILED_NIIT_OFF_V1"))));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        assertTrue(controls.isEmpty());
        assertEquals(19, result.size());
        return Map.copyOf(result);
    }

    // G1H-4's funded-cash cent check superseded exactly two B2-G ledgers in this set.
    // These pins come from the certified B3A L04 zero-NIIT controls, independently of T05.
    static String currentLedger(List<String> prior) {
        return switch (prior.getFirst()) {
            case "U02-NC-single" -> "03c286272fec0a126d5513f48bdedd7cca4a3931cbc39823568f34dac557a1a6";
            case "U02-AL-single" -> "ce6d4525d78f78976db4f1e22d338172d2fca5c392b1985dd38f94703430889f";
            default -> prior.get(16);
        };
    }

    static List<String> fields(String line) {
        return Arrays.stream(line.substring(1, line.length() - 1).split("\",\"", -1))
                .map(field -> field.replace("\"\"", "\"")).toList();
    }

    private static final String SEP = "I02-MI-product-SEP_IRA-PRIMARY";
    private static final Transition G2B = new Transition("G2B",
            "8f7b0cff39e5f7c9c35e6653fad3157bdeb4a897ac685b1714d7357374ae1123",
            "SEP, SIMPLE and the expanded employer accounts require Basic mode with state and local income taxes OFF.",
            "IllegalArgumentException", "controlled execution/publication", "TEMPORARY_RESTORATION_BLOCKER",
            "independent", "V4", "16", Map.of(
                    "inputDigest", "61b220a2bba8f9b519e7333206ae05d520cdeccf6be68bdde60d25d10b3254ca",
                    "stamp", "INDEPENDENT_STATE_OFF_NIIT_ON_V1/FEDERAL-ONLY-STATE-LOCAL-OFF-V1/NO_FEDERAL_SUCCESSION_REQUIRED",
                    "evidence", "61d1a567ac0574b6ccebce5f662892ac7e973b0a439009fe67f4827c0d10013b",
                    "ledgerDigest", "fbafa0a141b2c7a55ab7a440de1bdd958347ef98782fd9ea79aa8cc34f7e1a47",
                    "replay", "c2285d3f838978313cae56436b81ca13a41fbbde47a44db0b086c7a17f449bb5"));

    // Reuse the historical V9 oracles. The independent envelope and stamp have their own stream pins.
    private static Map<String, Transition> boundedAdmissions() {
        var result = new LinkedHashMap<String, Transition>();
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-G-PROPOSED-ADMISSION-TRANSITIONS.csv"))) {
            // This inventory contains quoted empty fields. Split before unescaping doubled quotes.
            lines.skip(1).map(ApprovedAdmissions::fields)
                    .filter(r -> r.get(6).equals("T02") && r.get(10).equals("V9")).forEach(r -> {
                assertEquals(44, r.size());
                assertEquals("BOUNDED_NIIT", r.get(9));
                assertEquals("EXPECTED_REFUSAL", r.get(25));
                var classification = r.get(26).equals("SpousalIraRmdUnavailable")
                        ? "ARCHITECTURAL_ADMISSION_COUPLING" : "NIIT_SOURCE_LIMITATION";
                assertNull(result.put(r.get(18), new Transition("G2C", r.get(19), r.get(27), r.get(26),
                        r.get(24), classification, "independent", "V10", r.get(11),
                        Map.of("evidence", r.get(15), "ledgerDigest", r.get(16), "replay", r.get(17)))));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        assertEquals(12, result.size());
        return Map.copyOf(result);
    }

    private static Map<String, Transition> readForward() {
        var result = new LinkedHashMap<String, Transition>();
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-E2-APPROVED-ADMISSION-TRANSITIONS.csv"))) {
            lines.skip(1).map(TaxCompatibilityTest::columns).forEach(r -> {
                assertEquals(22, r.size());
                assertEquals("CALCULATED", r.get(9));
                assertEquals("V10", r.get(11));
                assertNull(result.put(r.get(1), new Transition(r.get(0), r.get(2), r.get(3), r.get(4),
                        r.get(5), r.get(6), r.get(10), r.get(11), r.get(12),
                        Map.of("inputDigest", r.get(17), "stamp", r.get(18), "evidence", r.get(19),
                                "ledgerDigest", r.get(20), "replay", r.get(21)))));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        assertEquals(Set.of(ACCESS, "I02-MI-all18Owner", "I02-MI-all18Ben",
                "I02-FL-all18Owner", "I02-FL-all18Ben", "I02-FL-all18SpouseDiesOwner",
                "I02-FL-all18SpouseDiesBen"), result.keySet());
        return Map.copyOf(result);
    }
    static final Set<String> SHORTAGES = inventory("B10", 24);
    private static final Set<String> HOUSEHOLDS = inventory("C23", 22);
    private static final Set<String> RESTRICTED = inventory("C23", 24);
    private static final String BROKER_WITH_SS = "I03-MI-singleSurplusGrowBroker";
    private static final Map<String, Transition> ESTIMATOR_ACCOUNTS = estimatorAccounts();
    private static final Transition SS_REFUSAL = new Transition("C29", "",
            "Basic funding requires matching annual rules and income before tax funding, "
                    + "with Social Security and NIIT outside this proof.",
            "Refusal", "controlled execution/publication", "TEMPORARY_RESTORATION_BLOCKER",
            "independent", "", "", Map.of());
    private static final Map<String, Transition> BENEFITS = benefitAdmissions();
    private static final Transition CONDITIONAL_REFUSAL = new Transition("C25", "",
            "Basic estimated state tax does not yet support conditional benefits.",
            "BasicProjectionUnavailable", "independent admission", "TEMPORARY_RESTORATION_BLOCKER",
            "independent", "", "", Map.of());
    private static final Map<String, Transition> CONDITIONAL = conditionalAdmissions();

    private static final Map<String, Transition> CONVERSIONS = conversionAdmissions();

    // Only the 39 reviewed C23 exposures. The ten named refusals retain their financial boundaries.
    private static final Set<String> SUCCESSION_REFUSALS = Set.of("missingElection", "couplePrimaryDiesOldRmd",
            "couplePrimaryDiesFullOwner", "coupleSpouseDiesFullBen", "couplePrimaryDiesFullNoBenefitOwner",
            "couplePrimaryDiesFullNoBenefitNoPenBen", "couplePrimaryDiesRmdConvert", "couplePrimaryDiesRmdConvertBen",
            "coupleSpouseDiesRmdConvert", "coupleSpouseDiesRmdConvertBen");
    private static final Map<String, Transition> SUCCESSION = successionTransitions();

    private static Map<String, Transition> successionTransitions() {
        var changes = new HashMap<String, Transition>();
        var groups = Map.of(
                2027, List.of("couplePrimaryDiesYoung", "couplePrimaryDiesPension", "couplePrimaryDiesPensionSurv",
                        "coupleSpouseDiesBothPensionSurv", "couplePrimaryDiesCondDeath", "coupleSpouseDiesCondDeathLump",
                        "couplePrimaryDiesCondLife", "couplePrimaryDiesCondDate", "couplePrimaryDiesOldRmd", "couplePrimaryDiesBroker"),
                2033, List.of("reportedOwner", "reportedBen", "missingElection"),
                2035, List.of("couplePrimaryDiesRmd", "couplePrimaryDiesFullOwner", "coupleSpouseDiesFullBen",
                        "coupleSpouseDiesRmdBen", "couplePrimaryDiesRmdBen", "couplePrimaryDiesRmdConvert",
                        "couplePrimaryDiesRmdConvertBen", "coupleSpouseDiesRmdConvertBen", "coupleSpouseDiesRmdConvert",
                        "couplePrimaryDiesRmdConvertSched", "couplePrimaryDiesRmdConvertSchedBen",
                        "coupleSpouseDiesRmdConvertSched", "coupleSpouseDiesRmdConvertSchedBen",
                        "couplePrimaryDiesFullNoBenefitOwner", "couplePrimaryDiesFullNoBenefitNoPenBen",
                        "couplePrimaryDiesFullNoBenefitSchedOwner", "coupleSpouseDiesFullNoBenefitSchedBen",
                        "couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "coupleSpouseDiesFullNoBenefitNoPenSchedBen",
                        "couplePrimaryDiesFullSchedOwner", "coupleSpouseDiesFullSchedBen"),
                2036, List.of("coupleSpouseDiesRmdPost"),
                2040, List.of("all18Owner", "all18Ben", "scheduledOwner", "scheduledBen"));
        groups.forEach((year, profiles) -> profiles.forEach(profile -> {
            String id = "I03-MI-" + profile;
            assertTrue(RESTRICTED.contains(id), id);
            String detail = profile.equals("missingElection") ? "Review the spousal inheritance election."
                    : "The selected inheritance route does not support this account family.";
            assertNull(changes.put(id, new Transition("C23", "",
                    "Spousal IRA RMD treatment unavailable (" + year + "). A deceased-owned Traditional IRA requires "
                            + "certified retirement treatment. " + detail, "BasicProjectionUnavailable",
                    "independent admission", "TEMPORARY_RESTORATION_BLOCKER", "independent", "", "", Map.of())));
        }));
        assertEquals(39, changes.size());
        return Map.copyOf(changes);
    }

    private static Map<String, Transition> conversionAdmissions() {
        var refusal = new Transition("C24", "",
                "Basic estimated state tax does not yet support Roth conversions or bracket fill.",
                "BasicProjectionUnavailable", "independent admission", "TEMPORARY_RESTORATION_BLOCKER",
                "independent", "", "", Map.of());
        var changes = new HashMap<String, Transition>();
        inventory("C24", 16).stream().filter(id -> id.startsWith("I03-"))
                .forEach(id -> changes.put(id, refusal));
        assertEquals(5, changes.size());
        for (var id : List.of("I03-MI-coupleBothConvert", "I03-FL-positive",
                "I03-FL-positivePension", "I03-MI-positiveClean")) {
            assertTrue(RESTRICTED.contains(id), id);
            assertNull(changes.put(id, refusal));
        }
        return Map.copyOf(changes);
    }

    private static Map<String, Transition> conditionalAdmissions() {
        var changes = new HashMap<String, Transition>();
        inventory("C25", 16).stream().filter(id -> id.startsWith("I03-"))
                .forEach(id -> changes.put(id, CONDITIONAL_REFUSAL));
        assertEquals(3, changes.size());
        // These married requests reached the same gate only after C23 was restored.
        for (var id : List.of("I03-FL-positiveBelow", "I03-MI-positiveCleanBelow", "I03-MI-coupleCondToSpouse",
                "I03-MI-couplePrimaryDiesNoExposureCondLife", "I03-MI-coupleSpouseDiesNoExposureCondLife",
                "I03-MI-couplePrimaryDiesNoExposureCondDeath", "I03-MI-coupleSpouseDiesNoExposureCondDeath",
                "I03-MI-couplePrimaryDiesNoExposureCondDate", "I03-MI-couplePrimaryDiesNoExposureCondDeathLump")) {
            assertTrue(RESTRICTED.contains(id), id);
            assertNull(changes.put(id, CONDITIONAL_REFUSAL));
        }
        assertEquals(12, changes.size());
        return Map.copyOf(changes);
    }

    private static Map<String, Transition> benefitAdmissions() {
        var changes = new HashMap<String, Transition>();
        inventory("C29", 16).stream().filter(id -> id.startsWith("I03-"))
                .forEach(id -> changes.put(id, SS_REFUSAL));
        // The prior account gate masked this funding refusal until EST-RESTORE-3.
        assertNull(changes.put(BROKER_WITH_SS, SS_REFUSAL));
        assertEquals(7, changes.size());
        return Map.copyOf(changes);
    }

    private static Map<String, Transition> estimatorAccounts() {
        var products = Map.of(
                "I03-MI-singleRoth", "Roth IRA",
                "I03-MI-singleBroker", "Brokerage",
                "I03-MI-singleRmdBroker", "Brokerage",
                "I03-MI-singleBrokerGrow", "Brokerage",
                BROKER_WITH_SS, "Brokerage",
                "I03-MI-product-ROTH_IRA-PRIMARY", "Roth IRA",
                "I03-MI-product-ROTH_401K-PRIMARY", "Roth 401(k)",
                "I03-MI-product-BROKERAGE-PRIMARY", "Brokerage",
                "I03-MI-product-SEP_IRA-PRIMARY", "SEP IRA");
        assertEquals(inventory("C28", 16).stream().filter(id -> id.startsWith("I03-"))
                .collect(java.util.stream.Collectors.toSet()), products.keySet());
        var changes = new HashMap<String, Transition>();
        products.forEach((id, product) -> changes.put(id, new Transition("C28", "",
                "Basic estimated state tax does not yet support account type " + product + " or its ownership.",
                "BasicProjectionUnavailable", "independent admission", "TEMPORARY_RESTORATION_BLOCKER",
                "independent", "", "", Map.of())));
        return Map.copyOf(changes);
    }
    private static final String SINGLE_ONLY = "Basic estimated state tax currently supports single-person plans only.";
    private static final String SHORTAGE = "Optional[FundingFailure[calendarYear=2035, projectionYearIndex=1, "
            + "primaryAge=Optional[75], spouseAge=Optional[75], stage=WITHDRAWAL_ALLOCATION, owner=Optional.empty, "
            + "requiredAmount=30000.00, availableAmount=0.00, shortfallAmount=30000.00]]";

    record Transition(String group, String fingerprint, String diagnostic, String exception,
                      String stage, String classification, String entry, String authority, String schema,
                      Map<String, String> evidence) { }

    private static Set<String> inventory(String group, int column) {
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv"))) {
            return Set.of(lines.skip(1).map(TaxCompatibilityTest::columns)
                    .filter(row -> group.equals(row.getFirst())).findFirst().orElseThrow().get(column).split(" "));
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static Map<String, Transition> read(boolean federal) {
        var result = new LinkedHashMap<String, Transition>();
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-" + (federal ? "E" : "D") + "-APPROVED-ADMISSION-TRANSITIONS.csv"))) {
            lines.skip(1).map(TaxCompatibilityTest::columns).forEach(r -> {
                assertEquals(federal ? 22 : 16, r.size());
                assertEquals(ACCESS.equals(r.get(1)) ? "EXPECTED_REFUSAL" : "CALCULATED", r.get(9));
                assertNull(result.put(r.get(1), new Transition(r.get(0), r.get(2), r.get(3), r.get(4),
                        r.get(5), r.get(6), r.get(10), r.get(11), r.get(12),
                        federal ? Map.of("inputDigest", r.get(17), "stamp", r.get(18), "evidence", r.get(19),
                                "ledgerDigest", r.get(20), "replay", r.get(21)) : Map.of())));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        // The B2-C investigation, not the set of rows that happened to succeed, defines the population.
        var authorized = new HashMap<String, String>();
        for (var group : federal ? Set.of("B03", "B10", "C01") : Set.of("B01", "B02", "C26", "C27", "C02")) {
            for (var id : inventory(group, 22)) assertNull(authorized.put(id, group));
        }
        assertEquals(federal ? 41 : 46, result.size());
        assertEquals(authorized.keySet(), result.keySet());
        result.forEach((id, transition) -> assertEquals(authorized.get(id), transition.group(), id));
        return Collections.unmodifiableMap(result);
    }

    // Exact R1 primary suffixes. ON is the independent global-preference control.
    static final Set<String> BOUNDED_PENSIONS = Set.of("-FL-positivePension", "-MI-singleRetainGrow",
            "-MI-couplePrimaryDiesFullNoBenefitSchedOwner", "-MI-coupleSpouseDiesFullNoBenefitSchedBen");
    private static final Set<String> STRICT_PENSIONS = Set.of(
            "-MI-singlePension", "ON-MI-singlePension", "-MI-singlePensionClass", "-MI-singlePensionSS",
            "-MI-singleMultiPension", "-MI-singleRmdPension", "-MI-singleRmdPensionConvert", "-MI-singleRmdPensionSS",
            "-MI-couplePension", "-MI-coupleSpouseOnlyPension", "-MI-coupleBothPension",
            "-MI-couplePrimaryDiesPension", "-MI-couplePrimaryDiesPensionSurv", "-MI-coupleSpouseDiesBothPensionSurv",
            "-MI-couplePrimaryDiesNoExposurePension", "-MI-couplePrimaryDiesNoExposurePensionSurv");
    static final Map<String, Transition> PENSIONS = pensionAdmissions();

    private static Map<String, Transition> pensionAdmissions() {
        var changes = new HashMap<String, Transition>();
        for (var suffix : java.util.stream.Stream.concat(STRICT_PENSIONS.stream(), BOUNDED_PENSIONS.stream()).toList()) {
            boolean bounded = BOUNDED_PENSIONS.contains(suffix);
            String group = bounded ? "PENSION_BOUNDED" : "PENSION_STRICT";
            boolean succession = suffix.contains("Dies") && !suffix.contains("NoExposure");
            String pension = "This annuity-enabled calculation cannot establish complete NIIT treatment: "
                    + "Generic pension inputs cannot establish federal qualified-plan exclusion from NIIT. "
                    + "Original inputs and previous results are preserved.";
            String unavailable = "Spousal IRA RMD treatment unavailable (" + (bounded ? 2035 : 2027)
                    + "). Federal Traditional IRA succession is supported, but the selected calculation mode is unavailable.";
            changes.put("I02" + suffix, new Transition(group, "", succession ? unavailable : pension,
                    succession ? "SpousalIraRmdUnavailable" : "NiitUnsupportedInputException",
                    "controlled execution/publication", succession ? "ARCHITECTURAL_ADMISSION_COUPLING"
                            : "UNSUPPORTED_INCOME_CLASSIFICATION", "independent", bounded ? "V10" : "V4", "16", Map.of()));
            changes.put("I04" + suffix, new Transition(group, "", pension, "BasicProjectionUnavailable",
                    "independent admission", "STRICT_ESTIMATOR_REFUSAL", "independent", "V4", "21", Map.of()));
        }
        assertEquals(40, changes.size());
        return Map.copyOf(changes);
    }

    static final Set<String> BOUNDED_ESTIMATOR = Set.of(
            "I04-FL-positive", "I04-FL-positiveBelow", "I04-MI-all18Owner", "I04-MI-all18Ben",
            "I04-MI-singleBroker", "I04-MI-singleCashGrow", "I04-MI-singleRmdBroker",
            "I04-MI-singleRmdConvertBroker", "I04-MI-couplePrimaryDiesBroker", "I04-MI-singleSurplusGrowBroker",
            "I04-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "I04-MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen",
            "I04-MI-singleBrokerGrow", "I04-MI-product-BROKERAGE-PRIMARY");

    private static final Transition STRICT_ESTIMATOR = new Transition("EST8", "",
            "The state tax estimator with NIIT on is not supported.", "UnsupportedOperationException",
            "independent admission", "PERSISTENCE_ONLY_CONFIGURATION", "independent", "V4", "21", Map.of());

    // These controls bind the independently observed 2B runs to the original B1 inputs and refusals.
    private record DetailedNiit(String scope, String form, String input, Map<String, String> pins,
                                String priorBoundary, String priorComparison) { }

    private static final Map<String, DetailedNiit> DETAILED_NIIT = detailedNiit();
    private static final String NIIT_CONDITIONAL = "This annuity-enabled calculation cannot establish complete NIIT treatment: "
            + "Other taxable conditional income has no supported NIIT source qualification. "
            + "Original inputs and previous results are preserved.";

    private static Map<String, DetailedNiit> detailedNiit() {
        var controls = new LinkedHashMap<String, DetailedNiit>();
        try (var lines = Files.lines(Path.of("src/test/resources/detailed-niit.csv"))) {
            lines.skip(1).forEach(line -> {
                var f = line.split(",");
                assertEquals(9, f.length);
                assertTrue(f[0].startsWith("I06"));
                assertNull(controls.put(f[0], new DetailedNiit(f[1], f[2], f[3],
                        Map.of("evidence", f[4], "ledgerDigest", f[5], "replay", f[6]), f[7], f[8])));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        assertEquals(75, controls.size());
        assertEquals(51, controls.values().stream().filter(c -> c.scope().equals("STRICT")).count());
        assertEquals(18, controls.values().stream().filter(c -> c.scope().equals("BOUNDED")).count());
        assertEquals(6, controls.values().stream().filter(c -> c.scope().equals("HOLD")).count());
        return Map.copyOf(controls);
    }

    private static Transition entry(List<String> row, DetailedNiit control) {
        var refusal = row.get(34).split(" / ");
        assertEquals(control.input(), row.get(43));
        assertEquals("EXPECTED_REFUSAL", row.get(24));
        return new Transition("STATE_2B_" + control.scope(), control.input(), row.get(29), refusal[0], refusal[1],
                row.get(26), "independent", "V4", control.form(), control.pins());
    }

    static boolean verify(Map<String, String> row, Map<String, Object> result, String id) {
        var control = DETAILED_NIIT.get(id);
        if (control != null) {
            assertEquals(id, row.get("Scenario ID"));
            assertEquals(control.input(), row.get("Frozen probe SHA256"));
            assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"));
            if (control.scope().equals("HOLD")) {
                if (!control.priorBoundary().equals("CONDITIONAL")) return false; // Preview only.
                assertEquals("EXPECTED_REFUSAL", result.get("outcome"));
                assertEquals("controlled execution/publication", result.get("stage"));
                assertEquals("NiitUnsupportedInputException", result.get("result"));
                assertEquals(NIIT_CONDITIONAL, result.get("msg"));
                result.put("registerClassification", row.get("Restriction classification"));
            } else {
                verifyAccepted(result, id, new Transition("STATE_2B_" + control.scope(), control.input(),
                        row.get("Refusal message"), "", "", row.get("Restriction classification"),
                        "independent", "V4", control.form(), control.pins()));
            }
            return true;
        }
        if (PENSIONS.containsKey(id)) {
            var change = PENSIONS.get(id);
            assertEquals(row.get("Scenario ID"), id);
            assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"), id);
            assertEquals("CALCULATED", result.get("outcome"), () -> id + " " + result.get("msg"));
            assertEquals(change.entry(), result.get("entry"), id);
            assertEquals(change.authority(), "V" + result.get("authority"), id);
            assertEquals(change.schema(), result.get("schema").toString(), id);
            if (id.startsWith("I04")) assertEquals("INDEPENDENT_ESTIMATOR_NIIT_ON_V1", result.get("stamp"), id);
            result.put("registerClassification", "APPROVED_" + change.group());
            return true;
        }
        if (id.startsWith("I04")) {
            assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"), id);
            assertEquals(STRICT_ESTIMATOR.diagnostic(), row.get("Refusal message"), id);
            assertEquals(STRICT_ESTIMATOR.classification(), row.get("Restriction classification"), id);
            // Each decision is checked against both protected counterparts after all rows have run.
            if ("CALCULATED".equals(result.get("outcome"))) {
                assertEquals(4, result.get("authority"), id);
                assertEquals(21, result.get("schema"), id);
                assertEquals("INDEPENDENT_ESTIMATOR_NIIT_ON_V1", result.get("stamp"), id);
                result.put("registerClassification", BOUNDED_ESTIMATOR.contains(id)
                        ? "APPROVED_EST9_BOUNDED" : "APPROVED_EST8_STRICT");
            } else {
                assertEquals("EXPECTED_REFUSAL", result.get("outcome"), id);
                assertNotEquals(STRICT_ESTIMATOR.diagnostic(), result.get("msg"), id);
                result.put("registerClassification", "STRICT_ESTIMATOR_REFUSAL");
            }
            return true;
        }
        var account = ESTIMATOR_ACCOUNTS.get(id);
        var admission = CONVERSIONS.getOrDefault(id, CONDITIONAL.getOrDefault(id, BENEFITS.get(id)));
        if (SUCCESSION.containsKey(id)) {
            String profile = id.substring("I03-MI-".length());
            if (SUCCESSION_REFUSALS.contains(profile)) {
                String reason = switch (profile) {
                    case "missingElection" -> "Review the spousal inheritance election.";
                    case "couplePrimaryDiesOldRmd" -> "1960-or-later cohort";
                    default -> "supported version-1 schedule";
                };
                assertTrue(result.get("msg").toString().contains(reason), id);
            } else {
                admission = SUCCESSION.get(id);
            }
        }
        if (admission != null) {
            var original = account == null ? admission : account;
            assertEquals(id, row.get("Scenario ID"));
            assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"), id);
            assertEquals(RESTRICTED.contains(id) ? SINGLE_ONLY : original.diagnostic(),
                    row.get("Refusal message"), id);
            assertEquals(original.exception() + " / " + original.stage(), row.get("Notes"), id);
            assertEquals(original.classification(), row.get("Restriction classification"), id);
            assertEquals("CALCULATED", result.get("outcome"), () -> id + " " + result.get("msg"));
            assertEquals(4, result.get("authority"), id);
            assertEquals(21, result.get("schema"), id);
            assertEquals("INDEPENDENT_ESTIMATOR_NIIT_OFF_V1", result.get("stamp"), id);
            result.put("registerClassification", "APPROVED_" + admission.group());
            return true;
        }
        if (account != null || id.startsWith("I03-") && (HOUSEHOLDS.contains(id) || RESTRICTED.contains(id))) {
            assertEquals(id, row.get("Scenario ID"));
            assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"), id);
            assertEquals(account == null ? SINGLE_ONLY : account.diagnostic(), row.get("Refusal message"), id);
            assertEquals("BasicProjectionUnavailable / independent admission", row.get("Notes"), id);
            assertEquals("TEMPORARY_RESTORATION_BLOCKER", row.get("Restriction classification"), id);
            if (account != null || HOUSEHOLDS.contains(id)) {
                assertEquals("CALCULATED", result.get("outcome"), () -> id + " " + result.get("msg"));
                assertEquals(4, result.get("authority"), id);
                assertEquals(21, result.get("schema"), id);
                assertEquals("INDEPENDENT_ESTIMATOR_NIIT_OFF_V1", result.get("stamp"), id);
                result.put("registerClassification", account == null ? "APPROVED_C23" : "APPROVED_C28");
            } else {
                assertEquals("EXPECTED_REFUSAL", result.get("outcome"), id);
                assertEquals("BasicProjectionUnavailable", result.get("result"), id);
                assertEquals("independent admission", result.get("stage"), id);
                assertNotEquals(SINGLE_ONLY, result.get("msg"), id);
                result.put("registerClassification", row.get("Restriction classification"));
            }
            return true;
        }
        if (SHORTAGES.contains(id)) {
            assertEquals(row.get("Scenario ID"), id);
            assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"));
            assertEquals("EXPECTED_REFUSAL", result.get("outcome"));
            assertEquals(SHORTAGE, result.get("funding"), id);
            result.put("registerClassification", row.get("Restriction classification"));
            return true;
        }
        var change = DETAILED_D.get(id);
        if (change == null) change = DETAILED_CD2.getOrDefault(id, DETAILED_CD1.getOrDefault(id, DETAILED_CC.get(id)));
        if (change == null) change = DETAILED_CB.getOrDefault(id, DETAILED_CA.getOrDefault(id,
                DETAILED_B.getOrDefault(id, DETAILED_A.get(id))));
        if (change == null) change = SEP.equals(id) ? G2B : BOUNDED.getOrDefault(id,
                FORWARD.getOrDefault(id, REGISTER.getOrDefault(id, FEDERAL.get(id))));
        if (change == null) return false;
        assertEquals(row.get("Scenario ID"), id);
        assertEquals(row.get("Frozen probe SHA256"), change.fingerprint(), id);
        assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"), id);
        assertEquals(row.get("Refusal message"), change.diagnostic(), id);
        assertEquals(row.get("Notes"), change.exception() + " / " + change.stage(), id);
        assertEquals(row.get("Restriction classification"), change.classification(), id);
        verifyAccepted(result, id, change);
        return true;
    }

    static void verifyAccepted(Map<String, Object> result, String id, Transition change) {
        assertEquals(change.fingerprint(), result.get("fingerprint"), id);
        assertEquals("CALCULATED", result.get("outcome"), () -> id + " " + result.get("msg"));
        assertEquals(change.entry(), result.get("entry"), id);
        assertEquals(change.authority(), "V" + result.get("authority"), id);
        assertEquals(change.schema(), result.get("schema").toString(), id);
        change.evidence().forEach((key, value) -> assertEquals(value, result.get(key), id + " " + key));
        result.put("registerClassification", "APPROVED_" + change.group());
    }

    static String originalDigest(String stream, boolean includeState) throws IOException {
        var changes = new LinkedHashMap<>(FEDERAL);
        changes.remove(ACCESS);
        assertEquals(8, SHORTAGES.size());
        for (var id : SHORTAGES) {
            assertNull(changes.put(id, new Transition("B10", "",
                    "Spousal IRA RMD treatment unavailable (2035). The original Traditional IRA succession prerequisites are not satisfied.",
                    "SpousalIraRmdUnavailable", "controller projection", "TEMPORARY_RESTORATION_BLOCKER", "federal", "", "", Map.of())));
        }
        if (includeState) REGISTER.forEach((id, value) -> assertNull(changes.put(id, value)));
        return reverse(stream, changes);
    }

    static String certifiedDigest(String stream) throws IOException {
        return reverse(stream, new LinkedHashMap<>());
    }

    private static String reverse(String stream, Map<String, Transition> changes) throws IOException {
        FORWARD.forEach((id, value) -> assertNull(changes.put(id, value)));
        return digest(reverse(stream, changes, MedicareComparison.reconstructed(stream)));
    }

    static Path g2a(String stream) {
        return Path.of("target", "g2a-tax-" + stream + ".jsonl");
    }

    static Path estimatorOne(String stream) {
        return Path.of("target", "est1-tax-" + stream + ".jsonl");
    }

    private static Path estimatorTwo(String stream) {
        return Path.of("target", "est2-tax-" + stream + ".jsonl");
    }

    private static Path estimatorThree(String stream) {
        return Path.of("target", "est3-tax-" + stream + ".jsonl");
    }

    private static Path estimatorFour(String stream) {
        return Path.of("target", "est4-tax-" + stream + ".jsonl");
    }

    private static Path estimatorFive(String stream) {
        return Path.of("target", "est5-tax-" + stream + ".jsonl");
    }

    private static Path estimatorSix(String stream) {
        return Path.of("target", "est6-tax-" + stream + ".jsonl");
    }

    private static Path estimatorSeven(String stream) {
        return Path.of("target", "est7-tax-" + stream + ".jsonl");
    }

    private static Path estimatorEight(String stream) {
        return Path.of("target", "est8-tax-" + stream + ".jsonl");
    }

    private static Path r1(String stream) {
        return Path.of("target", "r1-tax-" + stream + ".jsonl");
    }

    private static Path b3a(String stream) {
        return Path.of("target", "b3a-tax-" + stream + ".jsonl");
    }

    private static Path groupA(String stream) {
        return Path.of("target", "reconstructed-group-a-tax-" + stream + ".jsonl");
    }

    private static Path groupB(String stream) {
        return Path.of("target", "reconstructed-group-b-tax-" + stream + ".jsonl");
    }

    private static Path groupCA(String stream) {
        return Path.of("target", "reconstructed-group-ca-tax-" + stream + ".jsonl");
    }

    private static Path groupCB(String stream) {
        return Path.of("target", "reconstructed-group-cb-tax-" + stream + ".jsonl");
    }

    private static Path groupCC(String stream) {
        return Path.of("target", "reconstructed-group-cc-tax-" + stream + ".jsonl");
    }

    private static Path groupCD1(String stream) {
        return Path.of("target", "reconstructed-group-cd1-tax-" + stream + ".jsonl");
    }

    private static Path groupCD2(String stream) {
        return Path.of("target", "reconstructed-group-cd2-tax-" + stream + ".jsonl");
    }

    private static Path groupD(String stream) {
        return Path.of("target", "reconstructed-group-d-tax-" + stream + ".jsonl");
    }

    static String reconstructGroupD(String stream) throws IOException {
        var changes = new LinkedHashMap<String, Transition>();
        try (var rows = Files.lines(Path.of("ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv"))) {
            rows.skip(1).map(TaxCompatibilityTest::columns).forEach(row -> {
                var control = DETAILED_NIIT.get(row.getFirst());
                if (control != null) changes.put(row.getFirst(), entry(row, control));
            });
        }
        assertEquals(DETAILED_NIIT.keySet(), changes.keySet());
        var previous = reverse(stream, changes, Path.of("target", "tax-" + stream + ".jsonl"));
        Files.writeString(groupD(stream), previous);
        return digest(previous);
    }

    private static void restoreDetailedPreview(ObjectNode row, Transition old, DetailedNiit control) {
        String prefix = "This annuity-enabled calculation cannot establish complete NIIT treatment: ";
        String suffix = " Original inputs and previous results are preserved.";
        row.put("comparison", control.priorComparison()).put("stage", old.stage()).put("result", old.exception())
                .put("msg", old.diagnostic()).put("outcome", "EXPECTED_REFUSAL")
                .putNull("authority").putNull("ownerAccessible").putNull("schema").putNull("stamp");
        row.put("niit", "STRICT");
        switch (control.priorBoundary()) {
            case "RESIDENCE" -> row.put("boundary", "CONFIGURATION").put("detail", old.diagnostic())
                    .put("niit", "UNAVAILABLE").put("requiredEvidence", "UNRESOLVED");
            case "EXECUTION" -> row.put("boundary", "EXECUTION_REQUIRED").put("detail", "");
            case "CONDITIONAL" -> row.put("boundary", "SOURCE").put("detail", NIIT_CONDITIONAL);
            case "PENSION" -> row.put("boundary", "SOURCE").put("detail", prefix
                    + "Generic pension inputs cannot establish federal qualified-plan exclusion from NIIT." + suffix);
            case "BROKERAGE" -> row.put("boundary", "SOURCE").put("detail", prefix
                    + "Brokerage assets have no supported realized-gain/basis attribution in this annuity release." + suffix);
            default -> throw new AssertionError(control);
        }
    }

    static String reconstructGroupCD2(String stream) throws IOException {
        var previous = reverse(stream, DETAILED_D, groupD(stream));
        Files.writeString(groupCD2(stream), previous);
        return digest(previous);
    }

    static String reconstructGroupCD1(String stream) throws IOException {
        var previous = reverse(stream, DETAILED_CD2, groupCD2(stream));
        Files.writeString(groupCD1(stream), previous);
        return digest(previous);
    }

    static String reconstructGroupCC(String stream) throws IOException {
        var previous = reverse(stream, DETAILED_CD1, groupCD1(stream));
        Files.writeString(groupCC(stream), previous);
        return digest(previous);
    }

    static String reconstructGroupCB(String stream) throws IOException {
        var previous = reverse(stream, DETAILED_CC, groupCC(stream));
        Files.writeString(groupCB(stream), previous);
        return digest(previous);
    }

    static String reconstructGroupCA(String stream) throws IOException {
        var previous = reverse(stream, DETAILED_CB, groupCB(stream));
        Files.writeString(groupCA(stream), previous);
        return digest(previous);
    }

    static String reconstructGroupB(String stream) throws IOException {
        var previous = reverse(stream, DETAILED_CA, groupCA(stream));
        Files.writeString(groupB(stream), previous);
        return digest(previous);
    }

    static String reconstructGroupA(String stream) throws IOException {
        var previous = reverse(stream, DETAILED_B, groupB(stream));
        Files.writeString(groupA(stream), previous);
        return digest(previous);
    }

    static String reconstructB3a(String stream) throws IOException {
        var previous = reverse(stream, DETAILED_A, groupA(stream));
        Files.writeString(b3a(stream), previous);
        return digest(previous);
    }

    static String reconstructR1(String stream) throws IOException {
        var previous = reverse(stream, PENSIONS, b3a(stream));
        Files.writeString(r1(stream), previous);
        return digest(previous);
    }

    static String reconstructEstimatorEight(String stream) throws IOException {
        var changes = new HashMap<String, Transition>();
        for (String id : BOUNDED_ESTIMATOR) {
            String reason = id.equals("I04-MI-singleCashGrow")
                    ? "This portfolio requires bounded NIIT, unavailable with the estimator."
                    : "Brokerage assets have no supported realized-gain/basis attribution in this annuity release.";
            changes.put(id, new Transition("EST9", "",
                    "This annuity-enabled calculation cannot establish complete NIIT treatment: " + reason
                            + " Original inputs and previous results are preserved.",
                    "BasicProjectionUnavailable", "independent admission", "STRICT_ESTIMATOR_REFUSAL",
                    "independent", "V4", "21", Map.of()));
        }
        var previous = reverse(stream, changes, r1(stream));
        Files.writeString(estimatorEight(stream), previous);
        return digest(previous);
    }

    static String reconstructEstimatorSeven(String stream) throws IOException {
        var input = estimatorEight(stream);
        var changes = new HashMap<String, Transition>();
        for (var line : Files.readAllLines(input)) {
            String id = JSON.readTree(line).required("id").asText();
            if (id.startsWith("I04")) assertNull(changes.put(id, STRICT_ESTIMATOR));
        }
        assertEquals(105, changes.size());
        var previous = reverse(stream, changes, input);
        Files.writeString(estimatorSeven(stream), previous);
        return digest(previous);
    }

    static String reconstructEstimatorSix(String stream) throws IOException {
        var previous = reverse(stream, SUCCESSION, estimatorSeven(stream));
        Files.writeString(estimatorSix(stream), previous);
        return digest(previous);
    }

    static String reconstructEstimatorFive(String stream) throws IOException {
        var previous = reverse(stream, CONVERSIONS, estimatorSix(stream));
        Files.writeString(estimatorFive(stream), previous);
        return digest(previous);
    }

    static String reconstructEstimatorFour(String stream) throws IOException {
        var previous = reverse(stream, CONDITIONAL, estimatorFive(stream));
        Files.writeString(estimatorFour(stream), previous);
        return digest(previous);
    }

    static String reconstructEstimatorThree(String stream) throws IOException {
        var previous = reverse(stream, BENEFITS, estimatorFour(stream));
        Files.writeString(estimatorThree(stream), previous);
        return digest(previous);
    }

    static String reconstructEstimatorTwo(String stream) throws IOException {
        var previous = reverse(stream, ESTIMATOR_ACCOUNTS, estimatorThree(stream));
        Files.writeString(estimatorTwo(stream), previous);
        return digest(previous);
    }

    static String reconstructEstimatorOne(String stream) throws IOException {
        var changes = new HashMap<String, Transition>();
        for (var id : inventory("C23", 16)) {
            if (!id.startsWith("I03-")) continue;
            assertTrue(HOUSEHOLDS.contains(id) ^ RESTRICTED.contains(id), id);
            changes.put(id, new Transition("C23", "", SINGLE_ONLY, "BasicProjectionUnavailable",
                    "independent admission", "TEMPORARY_RESTORATION_BLOCKER", "independent", "", "", Map.of()));
        }
        assertEquals(61, changes.size());
        var previous = reverse(stream, changes, estimatorTwo(stream));
        Files.writeString(estimatorOne(stream), previous);
        return digest(previous);
    }

    static String reconstructG2a(String stream, String g2bDigest) throws IOException {
        var g2b = Path.of("target", "g2b-tax-" + stream + ".jsonl");
        var previous = reverse(stream, BOUNDED, estimatorOne(stream));
        assertEquals(g2bDigest, digest(previous), stream);
        Files.writeString(g2b, previous);
        var prior = reverse(stream, Map.of(SEP, G2B), g2b);
        Files.writeString(g2a(stream), prior);
        return digest(prior);
    }

    private static String reverse(String stream, Map<String, Transition> changes, Path input) throws IOException {
        var seen = new HashSet<String>();
        var original = new StringBuilder();
        for (String line : Files.readAllLines(input)) {
            var row = (ObjectNode) JSON.readTree(line);
            String id = row.required("id").asText();
            var old = changes.get(id);
            if (old == null) {
                original.append(line).append('\n');
                continue;
            }
            assertTrue(seen.add(id), id);
            switch (stream) {
                case "compatibility" -> {
                    // Preserve the actual input, including absent mode, preference revision and plan digest.
                    row.retain("id", "mode", "resolved", "independent", "preference", "residence",
                            "planDigest", "fingerprint", "entry");
                    row.put("stage", old.stage()).put("result", old.exception()).put("msg", old.diagnostic())
                            .put("outcome", "EXPECTED_REFUSAL");
                    if (!old.classification().equals("SUPPLEMENT")) row.put("registerClassification", old.classification());
                }
                case "policy" -> row.put("admission", old.classification().equals("INVALID_INPUT") ? "INVALID" : "REFUSED")
                        .putNull("authority").putNull("annualSchema");
                case "capability" -> {
                    row.remove("observedNiit");
                    if (DETAILED_NIIT.containsKey(id)) {
                        restoreDetailedPreview(row, old, DETAILED_NIIT.get(id));
                        break;
                    }
                    boolean growth = id.equals("I02-MI-singleCashGrow");
                    if (old == PENSIONS.get(id)) {
                        assertFalse(row.required("alias").asBoolean(), id);
                        assertEquals(BOUNDED_PENSIONS.contains(id.substring(3)) ? "BOUNDED" : "STRICT",
                                row.required("niit").asText(), id);
                        row.put("niit", "STRICT");
                        if (id.startsWith("I02")) {
                            boolean succession = old.exception().equals("SpousalIraRmdUnavailable");
                            var federal = (ObjectNode) row.required("federal");
                            federal.put("profile", "ORDINARY").put("restriction", succession
                                    ? "MODE_INTEGRATION_UNAVAILABLE" : "TAX_SOURCE_ATTRIBUTION_UNSUPPORTED")
                                    .put("detail", old.diagnostic());
                            row.put("boundary", succession ? "RETIREMENT" : "SOURCE").put("detail", old.diagnostic());
                        }
                    } else if (old.group().equals("EST9")) {
                        assertFalse(row.required("alias").asBoolean(), id);
                        assertEquals("BOUNDED", row.required("niit").asText(), id);
                        row.put("niit", "STRICT");
                    } else if (old == STRICT_ESTIMATOR || old == DETAILED_A.get(id) || old == DETAILED_B.get(id)) {
                        row.put("boundary", "CONFIGURATION").put("detail", old.diagnostic())
                                .put("niit", "UNAVAILABLE").put("requiredEvidence", "UNRESOLVED");
                    } else if (BOUNDED.containsKey(id)) {
                        var federal = (ObjectNode) row.required("federal");
                        assertEquals("BOUNDED_NIIT", federal.required("profile").asText());
                        federal.put("profile", "ORDINARY");
                        row.put("niit", "STRICT");
                        if (!growth) {
                            boolean succession = old.exception().equals("SpousalIraRmdUnavailable");
                            federal.put("restriction", succession ? "MODE_INTEGRATION_UNAVAILABLE"
                                    : "TAX_SOURCE_ATTRIBUTION_UNSUPPORTED").put("detail", old.diagnostic());
                            row.put("boundary", succession ? "RETIREMENT" : "SOURCE").put("detail", old.diagnostic());
                        }
                    } else if (SEP.equals(id)) {
                        var federal = (ObjectNode) row.required("federal");
                        assertEquals("SEP_SIMPLE", federal.required("profile").asText());
                        federal.put("profile", "ORDINARY");
                    } else if (!DETAILED_D.containsKey(id) && !DETAILED_CD2.containsKey(id) && !DETAILED_CD1.containsKey(id) && !DETAILED_CC.containsKey(id) && !DETAILED_CB.containsKey(id)
                            && !DETAILED_CA.containsKey(id) && !REGISTER.containsKey(id)
                            && !Set.of("C23", "C24", "C25", "C28", "C29").contains(old.group())) {
                        assertFalse(row.required("alias").asBoolean());
                        var federal = (ObjectNode) row.required("federal");
                        String reason = switch (old.group()) {
                            case "B03", "E2" -> "MODE_INTEGRATION_UNAVAILABLE";
                            case "C01" -> "TAX_SOURCE_ATTRIBUTION_UNSUPPORTED";
                            case "B10" -> "UNSUPPORTED_POLICY_OR_ACCOUNT";
                            default -> throw new AssertionError(id);
                        };
                        if (FORWARD.containsKey(id)) {
                            federal.put("profile", "ORDINARY");
                            row.put("niit", "STRICT");
                        }
                        if (old.group().equals("B10")) {
                            federal.put("profile", "ORDINARY");
                            ((ObjectNode) federal.required("retirement")).put("status", "FEDERAL_COMPOSITION_UNSUPPORTED")
                                    .putNull("election").put("deathYearMinimumPolicy", false).put("refusal", reason)
                                    .put("detail", "The original Traditional IRA succession prerequisites are not satisfied.");
                            row.put("requiredEvidence", "ORDINARY_ANNUAL")
                                    .put("niit", id.startsWith("L03") ? "STRICT" : "LEGACY_OMITTED");
                        }
                        federal.put("restriction", reason).put("detail", old.diagnostic());
                        row.remove("observedProfile");
                        row.putNull("funding").put("boundary", old.group().equals("C01") ? "SOURCE" : "RETIREMENT")
                                .put("detail", old.diagnostic());
                    }
                    row.put("comparison", DETAILED_CA.containsKey(id) || DETAILED_CB.containsKey(id) || DETAILED_CC.containsKey(id)
                            || DETAILED_CD1.containsKey(id) || DETAILED_CD2.containsKey(id) || DETAILED_D.containsKey(id)
                            ? (old.exception().equals("UnsupportedOperationException") ? "WORKER_RESTRICTION" : "POST_SELECTION_REFUSAL")
                            : SEP.equals(id) || growth || old.group().equals("C29") ? "POST_SELECTION_REFUSAL"
                            : old.classification().equals("SUPPLEMENT") ? "NON_EQUIVALENT_T02"
                            : REGISTER.containsKey(id) || (id.startsWith("I04") && old == PENSIONS.get(id))
                            || Set.of("C23", "C24", "C25", "C28", "EST9").contains(old.group())
                                    ? "WORKER_RESTRICTION" : "EXACT_BOUNDARY").put("stage", old.stage())
                            .put("result", old.exception()).put("msg", old.diagnostic()).put("outcome", "EXPECTED_REFUSAL")
                            .putNull("authority").putNull("ownerAccessible").putNull("schema").putNull("stamp");
                }
                default -> throw new AssertionError(stream);
            }
            original.append(JSON.writeValueAsString(row)).append('\n');
        }
        assertEquals(changes.keySet(), seen);
        return original.toString();
    }
}
