# Change Log

## Unreleased

- Hybrid JWT and access control now match `skipPathPrefixes` on whole segments. `/health` covers `/health` and `/health/live` but excludes `/health-admin`. A trailing slash matches descendants only. Blank entries are ignored. Access control denies unresolved endpoints with HTTP 403 (`ERR10098`). It rejects dot segments before skip checks with HTTP 400 (`ERR10099`). **Before upgrading**, remove literal and encoded dot segments from client and proxy paths, configure explicit skips for intended sibling paths and include `ERR10098` and `ERR10099` in custom `status.yml` files.

- Run SchemaHandler before hybrid access control. For POST and GET commands, `requestBody` now exposes the same legacy `data` or JSON-RPC `params` map passed to the service. **Before upgrading**, rewrite envelope paths such as `requestBody.data.x` and `requestBody.params.x` to `requestBody.x`. Check both property paths and comparison values marked as expressions. Review negative and null checks first. An obsolete path can evaluate to null and silently allow a request. The handler warns about possible envelope paths in rules assigned under `req-acc` at startup and on the first access check after a rule reload. Keep nested paths only if the service data itself has a field named `data` or `params`. Null service data remains absent even if an envelope is attached. Custom chains without schema data may supply a parsed map or list through `REQUEST_BODY`. Raw fallback attachments stay out of the payload. Rules that read an unavailable body receive HTTP 403. Role-only rules retain their normal decisions. Custom executors must use the supplied map directly so the handler can observe body lookups. Return stable map instances from `getEndpointRules()` and `getRules()` until configuration changes. A new instance triggers a fresh scan and can repeat migration warnings.

## [2.5.1](https://github.com/networknt/light-hybrid-4j/tree/2.5.1) (2026-11-21)

**Commits:**

- upgrade to version 2.5.1 before release in 2.x branch ([ad41595](https://github.com/networknt/light-hybrid-4j/commit/ad415951191d00c584727a064b9c2052c18ccc2a)) (by Steve Hu)
- upgrade logback to 1.6.8 from 1.6.7 ([2451834](https://github.com/networknt/light-hybrid-4j/commit/2451834e627c73442bd30bb9025125b62ed9e0e1)) (by Steve Hu)
- upgrade logback to 1.6.7 from 1.6.6 ([66c9394](https://github.com/networknt/light-hybrid-4j/commit/66c9394867d98014423259a68954a7e276b298e1)) (by Steve Hu)
- upgrade maven-version to 2.25.2 from 2.23.0 ([ca167ad](https://github.com/networknt/light-hybrid-4j/commit/ca167ad225e5b29f12563c6dfa8cb6b6b3a21b45)) (by Steve Hu)
- upgrade maven-surefire to 3.6.1 from 3.6.0 ([fc68ece](https://github.com/networknt/light-hybrid-4j/commit/fc68ece9f5b842d7f749e10e521b38327212ec2a)) (by Steve Hu)
- upgrade to version 2.5.1-SNAPSHOT after release in 2.x branch ([d8b198f](https://github.com/networknt/light-hybrid-4j/commit/d8b198f592d51eec22d932a15d3f6d54482a1c82)) (by Steve Hu)

## [2.5.0](https://github.com/networknt/light-hybrid-4j/tree/2.5.0) (2026-11-04)

**Commits:**

- upgrade to version 2.5.0 before release in 2.x branch ([25e28c1](https://github.com/networknt/light-hybrid-4j/commit/25e28c14a3abcd820591c571152a7fd309c0d659)) (by Steve Hu)
- upgrade to version 2.5.0-SNAPSHOT after release in 2.x branch ([be30bb2](https://github.com/networknt/light-hybrid-4j/commit/be30bb20fd682def12c7492743e987b7ec710a3f)) (by Steve Hu)
- upgrade jackson to 2.22.4 from 2.22.3 ([9e0e3c7](https://github.com/networknt/light-hybrid-4j/commit/9e0e3c77f694f59d3d656e3817d5c6a7d4a44deb)) (by Steve Hu)
- upgrade logback to 1.6.6 from 1.6.5 ([9060ed7](https://github.com/networknt/light-hybrid-4j/commit/9060ed7724c00d4a5c7f6dc22aa7bedacbb54775)) (by Steve Hu)
- upgrade maven-version to 2.23.0 from 2.22.0 ([e4c7652](https://github.com/networknt/light-hybrid-4j/commit/e4c76524d98737739581b43c5d12ecc9e2284f7f)) (by Steve Hu)
- upgrade to version 2.4.2-SNAPSHOT after release in master branch ([017d72b](https://github.com/networknt/light-hybrid-4j/commit/017d72b92130e7b0c5de274ac31164e2fe2f020f)) (by Steve Hu)

## [2.4.1](https://github.com/networknt/light-hybrid-4j/tree/2.4.1) (2026-10-11)

**Commits:**

- upgrade to version 2.4.1 before release in master branch ([2772855](https://github.com/networknt/light-hybrid-4j/commit/27728552f64ab9d6f876ee5044984064617b9a7e)) (by Steve Hu)
- upgrade maven-gpg to 3.2.8 from 3.2.7 ([15aaaf8](https://github.com/networknt/light-hybrid-4j/commit/15aaaf8e5dabc7e6dc2c53c736f0fdb6aaf8bfdc)) (by Steve Hu)
- build: upgrade JUnit to 6.1.3 ([be759c1](https://github.com/networknt/light-hybrid-4j/commit/be759c190f7a8ecc258e9e1bdf2614a44c343407)) (by Steve Hu)
- upgrade udertow to 2.4.4.Final from 2.4.1.Final ([8944485](https://github.com/networknt/light-hybrid-4j/commit/8944485da6743bf57ca663445287cc4263041393)) (by Steve Hu)
- upgrade logback to 1.6.5 from 1.6.3 ([f9faca1](https://github.com/networknt/light-hybrid-4j/commit/f9faca1168b367f30abf09d8c7086631ad790b4c)) (by Steve Hu)
- upgrade json-schema-validator to 2.0.8 from 2.0.7 ([fb09009](https://github.com/networknt/light-hybrid-4j/commit/fb09009518d4bd2e70eec02f2972fe7956dd40e8)) (by Steve Hu)
- upgrade to version 2.4.1-SNAPSHOT after release in master branch ([0f55a7a](https://github.com/networknt/light-hybrid-4j/commit/0f55a7afc62d81c213493ce8643f5b3677cc2e4c)) (by Steve Hu)

## [2.4.0](https://github.com/networknt/light-hybrid-4j/tree/2.4.0) (2026-10-07)

**Commits:**

- upgrade to version 2.4.0 before release in master branch ([161abc3](https://github.com/networknt/light-hybrid-4j/commit/161abc39dfc4eeb52c98d88443b07deb27e64fe7)) (by Steve Hu)
- upgrade maven-javadoc to 3.12.0 from 3.4.1 ([bf3501f](https://github.com/networknt/light-hybrid-4j/commit/bf3501f0eb382207bb2702f8db86e86ab1652255)) (by Steve Hu)
- upgrade maven-version to 2.22.0 from 2.4 ([5b0454b](https://github.com/networknt/light-hybrid-4j/commit/5b0454b7936d89af2d64b8df88b79e80359c8e4b)) (by Steve Hu)
- upgrade mockito to 5.24.0 ([4fb573d](https://github.com/networknt/light-hybrid-4j/commit/4fb573dcb3d13db3bb325f0a84623658b909c580)) (by Steve Hu)
- upgrade slf4j to 2.0.20 from 2.0.19 ([dd0e940](https://github.com/networknt/light-hybrid-4j/commit/dd0e94044104da86837376d7944ce6c90ba5efde)) (by Steve Hu)
- upgrade jose4j to 0.9.7 from 0.9.6 ([435a348](https://github.com/networknt/light-hybrid-4j/commit/435a3480f13a6cc339ff298311913cbeb8fb40bd)) (by Steve Hu)
- upgrade jackson to 2.22.3 from 2.22.1 ([52926d1](https://github.com/networknt/light-hybrid-4j/commit/52926d146381cef1b7f4cce97698caf47fd24fa3)) (by Steve Hu)
- upgrade to version 2.3.8-SNAPSHOT after release in master branch ([5dd0d26](https://github.com/networknt/light-hybrid-4j/commit/5dd0d26c3d473ef3bae6e6bb685b64f5ee12fb60)) (by Steve Hu)
- upgrade slf4j to 2.0.19 from 2.0.17 ([4481b34](https://github.com/networknt/light-hybrid-4j/commit/4481b34a17fdd0a3b9dd4f22b31c43a8a697c03d)) (by Steve Hu)
- upgrade maven-surefire to 3.6.0 ([c4fb048](https://github.com/networknt/light-hybrid-4j/commit/c4fb0488a8ce3d347c245b2c9fc2e59ea325e6ae)) (by Steve Hu)
- upgrade logback to 1.6.3 from 1.5.37 ([b7f2d9f](https://github.com/networknt/light-hybrid-4j/commit/b7f2d9f9520595442863cb03cb87237b1c626648)) (by Steve Hu)
- Remove obsolete javadoc-packagelist-maven-plugin workaround ([355b214](https://github.com/networknt/light-hybrid-4j/commit/355b2148372b577d1326e12c98a93498394f7da6)) (by Steve Hu)
- upgrade central-publishing-maven to 0.11.0 from 0.7.0 ([8d8303e](https://github.com/networknt/light-hybrid-4j/commit/8d8303e18ede0365fd53124c1d1be660e2c4288c)) (by Steve Hu)
- fixes #188 upgrade to 2.0.7 json schema validator ([6be27fe](https://github.com/networknt/light-hybrid-4j/commit/6be27fe9d483e4637fb13f62d2d2e76a096afb9b)) (by Steve Hu)
- update json-schema-validator version to 2.0.7 ([50fc704](https://github.com/networknt/light-hybrid-4j/commit/50fc70445f14adddf98aa03d9bf3be8ae264ab28)) (by Steve Hu)
- fix json schema validator migration parity ([5b962b4](https://github.com/networknt/light-hybrid-4j/commit/5b962b40a9d596a2aec091b47fe5c13ade735d8e)) (by Steve Hu)
- fixes #188 upgrade json-schema-validator to 2.0.5 from 1.5.1 ([2e80324](https://github.com/networknt/light-hybrid-4j/commit/2e8032484d991f1f8754aa14066a1626361899e8)) (by Steve Hu)
- update json-schema-validator version to 2.0.5 ([d70ced0](https://github.com/networknt/light-hybrid-4j/commit/d70ced0be4cf4163a5b386626f110b63b862e690)) (by Steve Hu)
- upgrade to version 2.3.8-SNAPSHOT after release in master branch ([c32f1db](https://github.com/networknt/light-hybrid-4j/commit/c32f1dbdee35d860b5cf984736d9066d3e79bb4f)) (by Steve Hu)

## [2.3.7](https://github.com/networknt/light-hybrid-4j/tree/2.3.7) (2026-08-12)


**Merged pull requests:**


## [2.3.6](https://github.com/networknt/light-hybrid-4j/tree/2.3.6) (2026-08-05)


**Merged pull requests:**


## [2.3.5](https://github.com/networknt/light-hybrid-4j/tree/2.3.5) (2026-07-29)


**Merged pull requests:**




## [2.3.4](https://github.com/networknt/light-hybrid-4j/tree/2.3.4) (2026-05-05)


**Merged pull requests:**


- fixes \#183 replace RuleLoaderStartupHook with MultiThreadRuleExecutor [\#184](https://github.com/networknt/light-hybrid-4j/pull/184) ([stevehu](https://github.com/stevehu))
- fixes \#179 implement tools/list RPC method [\#180](https://github.com/networknt/light-hybrid-4j/pull/180) ([stevehu](https://github.com/stevehu))
- fixes \#177 fix JSON-RPC 2.0 Error Mapping [\#178](https://github.com/networknt/light-hybrid-4j/pull/178) ([stevehu](https://github.com/stevehu))
- fixes \#171 migrate to JSON RPC 2.0 with dual protocol support [\#172](https://github.com/networknt/light-hybrid-4j/pull/172) ([stevehu](https://github.com/stevehu))


## [2.3.3](https://github.com/networknt/light-hybrid-4j/tree/2.3.3) (2026-02-19)


**Merged pull requests:**




## [2.3.2](https://github.com/networknt/light-hybrid-4j/tree/2.3.2) (2026-02-02)


**Merged pull requests:**


- Issue166 [\#167](https://github.com/networknt/light-hybrid-4j/pull/167) ([stevehu](https://github.com/stevehu))


## [2.3.1](https://github.com/networknt/light-hybrid-4j/tree/2.3.1) (2025-09-19)


**Merged pull requests:**


- [pre-commit.ci] pre-commit autoupdate [\#162](https://github.com/networknt/light-hybrid-4j/pull/162) ([pre-commit-ci](https://github.com/apps/pre-commit-ci))


## [2.3.0](https://github.com/networknt/light-hybrid-4j/tree/2.3.0) (2025-06-25)


**Merged pull requests:**




## [2.2.2](https://github.com/networknt/light-hybrid-4j/tree/2.2.2) (2025-06-05)


**Merged pull requests:**


- Multiple Handler Packages Configuration Option [\#159](https://github.com/networknt/light-hybrid-4j/pull/159) ([KalevGonvick](https://github.com/KalevGonvick))


## [2.2.1](https://github.com/networknt/light-hybrid-4j/tree/2.2.1) (2025-03-22)


**Merged pull requests:**




## [2.2.0](https://github.com/networknt/light-hybrid-4j/tree/2.2.0) (2025-02-12)


**Merged pull requests:**


- using ExchangeCompleteListener with DirectByteBuffer cleanup in Undertow [\#156](https://github.com/networknt/light-hybrid-4j/pull/156) ([atmoshaman](https://github.com/atmoshaman))
- Updated JsonHandler to account for missing audit info. [\#153](https://github.com/networknt/light-hybrid-4j/pull/153) ([KalevGonvick](https://github.com/KalevGonvick))
- fixes \#125 implement isSkipAuth method in the jwt handler [\#151](https://github.com/networknt/light-hybrid-4j/pull/151) ([stevehu](https://github.com/stevehu))
- clean direct buffer [\#150](https://github.com/networknt/light-hybrid-4j/pull/150) ([atmoshaman](https://github.com/atmoshaman))


## [2.1.37](https://github.com/networknt/light-hybrid-4j/tree/2.1.37) (2024-09-20)


**Merged pull requests:**


## [2.1.36](https://github.com/networknt/light-hybrid-4j/tree/2.1.36) (2024-08-27)


**Merged pull requests:**


## [2.1.35](https://github.com/networknt/light-hybrid-4j/tree/2.1.35) (2024-08-17)


**Merged pull requests:**


- fixes \#146 use security.yml for config and remove dup JwtVerifier ins… [\#147](https://github.com/networknt/light-hybrid-4j/pull/147) ([stevehu](https://github.com/stevehu))
- fixes \#144 add schema handler to use handler chain [\#145](https://github.com/networknt/light-hybrid-4j/pull/145) ([stevehu](https://github.com/stevehu))
- fixes \#142 upgrade json-schema-validator to 1.5.0 [\#143](https://github.com/networknt/light-hybrid-4j/pull/143) ([stevehu](https://github.com/stevehu))
## [2.1.34](https://github.com/networknt/light-hybrid-4j/tree/2.1.34) (2024-06-22)


**Merged pull requests:**


- [pre-commit.ci] pre-commit autoupdate [\#141](https://github.com/networknt/light-hybrid-4j/pull/141) ([pre-commit-ci](https://github.com/apps/pre-commit-ci))


## [2.1.33](https://github.com/networknt/light-hybrid-4j/tree/2.1.33) (2024-03-31)


**Merged pull requests:**




## [2.1.32](https://github.com/networknt/light-hybrid-4j/tree/2.1.32) (2024-02-27)


**Merged pull requests:**


- [pre-commit.ci] pre-commit autoupdate [\#140](https://github.com/networknt/light-hybrid-4j/pull/140) ([pre-commit-ci](https://github.com/apps/pre-commit-ci))
- fixes \#138 add pre-commit hook and apply it [\#139](https://github.com/networknt/light-hybrid-4j/pull/139) ([stevehu](https://github.com/stevehu))
- fixes \#136 Use NoneDecryptedInstance to load the config for registerM… [\#137](https://github.com/networknt/light-hybrid-4j/pull/137) ([stevehu](https://github.com/stevehu))


## [2.1.31](https://github.com/networknt/light-hybrid-4j/tree/2.1.31) (2024-01-16)


**Merged pull requests:**


- fixes \#134 Fix test cases by adding a server2 with jwks endpoint [\#135](https://github.com/networknt/light-hybrid-4j/pull/135) ([stevehu](https://github.com/stevehu))
- fixes \#132 disable some test cases that is relying on jwks endpoint [\#133](https://github.com/networknt/light-hybrid-4j/pull/133) ([stevehu](https://github.com/stevehu))
- fixes \#130 replace system.out.println with logger [\#131](https://github.com/networknt/light-hybrid-4j/pull/131) ([stevehu](https://github.com/stevehu))


## [2.1.30](https://github.com/networknt/light-hybrid-4j/tree/2.1.30) (2023-11-21)


**Merged pull requests:**




## [2.1.29](https://github.com/networknt/light-hybrid-4j/tree/2.1.29) (2023-11-19)


**Merged pull requests:**


- fixes \#127 refactor module registry to add config name [\#128](https://github.com/networknt/light-hybrid-4j/pull/128) ([stevehu](https://github.com/stevehu))
- fixes \#125 sync the hybrid-security.yml with the security.yml in ligh… [\#126](https://github.com/networknt/light-hybrid-4j/pull/126) ([stevehu](https://github.com/stevehu))


## [2.1.28](https://github.com/networknt/light-hybrid-4j/tree/2.1.28) (2023-10-24)


**Merged pull requests:**




## [2.1.27](https://github.com/networknt/light-hybrid-4j/tree/2.1.27) (2023-10-04)


**Merged pull requests:**




## [2.1.26](https://github.com/networknt/light-hybrid-4j/tree/2.1.26) (2023-08-17)


**Merged pull requests:**


## [2.1.25](https://github.com/networknt/light-hybrid-4j/tree/2.1.25) (2023-08-08)


**Merged pull requests:**




## [2.1.24](https://github.com/networknt/light-hybrid-4j/tree/2.1.24) (2023-08-07)


**Merged pull requests:**




## [2.1.23](https://github.com/networknt/light-hybrid-4j/tree/2.1.23) (2023-07-11)


**Merged pull requests:**




## [2.1.22](https://github.com/networknt/light-hybrid-4j/tree/2.1.22) (2023-06-22)


**Merged pull requests:**




## [2.1.21](https://github.com/networknt/light-hybrid-4j/tree/2.1.21) (2023-06-22)


**Merged pull requests:**




## [2.1.20](https://github.com/networknt/light-hybrid-4j/tree/2.1.20) (2023-06-17)


**Merged pull requests:**


## [2.1.19](https://github.com/networknt/light-hybrid-4j/tree/2.1.19) (2023-06-05)


**Merged pull requests:**




## [2.1.18](https://github.com/networknt/light-hybrid-4j/tree/2.1.18) (2023-05-06)


**Merged pull requests:**




## [2.1.17](https://github.com/networknt/light-hybrid-4j/tree/2.1.17) (2023-05-05)


**Merged pull requests:**


## [2.1.16](https://github.com/networknt/light-hybrid-4j/tree/2.1.16) (2023-04-28)


**Merged pull requests:**




## [2.1.15](https://github.com/networknt/light-hybrid-4j/tree/2.1.15) (2023-04-19)


**Merged pull requests:**


## [2.1.14](https://github.com/networknt/light-hybrid-4j/tree/2.1.14) (2023-04-19)


**Merged pull requests:**




## [2.1.13](https://github.com/networknt/light-hybrid-4j/tree/2.1.13) (2023-04-19)


**Merged pull requests:**


## [2.1.12](https://github.com/networknt/light-hybrid-4j/tree/2.1.12) (2023-04-14)


**Merged pull requests:**




## [2.1.11](https://github.com/networknt/light-hybrid-4j/tree/2.1.11) (2023-04-10)


**Merged pull requests:**


## [2.1.10](https://github.com/networknt/light-hybrid-4j/tree/2.1.10) (2023-04-06)


**Merged pull requests:**


## [2.1.9](https://github.com/networknt/light-hybrid-4j/tree/2.1.9) (2023-03-30)


**Merged pull requests:**




## [2.1.8](https://github.com/networknt/light-hybrid-4j/tree/2.1.8) (2023-03-06)


**Merged pull requests:**


- fixes \#123 update the JwtVerifyHandler to get the token from the auth… [\#124](https://github.com/networknt/light-hybrid-4j/pull/124) ([stevehu](https://github.com/stevehu))
## [2.1.7](https://github.com/networknt/light-hybrid-4j/tree/2.1.7) (2023-02-14)


**Merged pull requests:**




## [2.1.6](https://github.com/networknt/light-hybrid-4j/tree/2.1.6) (2023-02-06)


**Merged pull requests:**


## [2.1.5](https://github.com/networknt/light-hybrid-4j/tree/2.1.5) (2023-01-04)


**Merged pull requests:**


- fixes \#121 update jwt verification signature [\#122](https://github.com/networknt/light-hybrid-4j/pull/122) ([stevehu](https://github.com/stevehu))
- fixes \#119 add skipVerifyScopeWithoutSpec flag to hybrid-security.yml [\#120](https://github.com/networknt/light-hybrid-4j/pull/120) ([stevehu](https://github.com/stevehu))
- fixes \#117 update openapi-security.yml to add jwtCacheFullSize [\#118](https://github.com/networknt/light-hybrid-4j/pull/118) ([stevehu](https://github.com/stevehu))
## [2.1.4](https://github.com/networknt/light-hybrid-4j/tree/2.1.4) (2022-11-30)


**Merged pull requests:**


- fixes \#115 upgrade classgraph to version 4.8.149 [\#116](https://github.com/networknt/light-hybrid-4j/pull/116) ([stevehu](https://github.com/stevehu))
## [2.1.3](https://github.com/networknt/light-hybrid-4j/tree/2.1.3) (2022-11-10)


**Merged pull requests:**


## [2.1.2](https://github.com/networknt/light-hybrid-4j/tree/2.1.2) (2022-10-22)


**Merged pull requests:**


- fixes \#110 pass in request path to verifyJwt to support mulitple OAut… [\#111](https://github.com/networknt/light-hybrid-4j/pull/111) ([stevehu](https://github.com/stevehu))
- fixes \#108 update hybrid-security.yml to use JsonWebKeySet for keyRes… [\#109](https://github.com/networknt/light-hybrid-4j/pull/109) ([stevehu](https://github.com/stevehu))
- fixes \#106 add providerId to the security.yml for oauth key service [\#107](https://github.com/networknt/light-hybrid-4j/pull/107) ([stevehu](https://github.com/stevehu))
- fixes \#104 externalize rpc-router.yml and revised the test cases [\#105](https://github.com/networknt/light-hybrid-4j/pull/105) ([stevehu](https://github.com/stevehu))
- fixes \#102 update JWT verification to use SecurityConfig [\#103](https://github.com/networknt/light-hybrid-4j/pull/103) ([stevehu](https://github.com/stevehu))
## [2.1.1](https://github.com/networknt/light-hybrid-4j/tree/2.1.1) (2022-04-26)


**Merged pull requests:**


- fixes \#99 add more trace in AbstractRpcHandler to detect the reason f… [\#100](https://github.com/networknt/light-hybrid-4j/pull/100) ([stevehu](https://github.com/stevehu))
## [2.1.0](https://github.com/networknt/light-hybrid-4j/tree/2.1.0) (2022-02-27)


**Merged pull requests:**


- fixes \#97 Add method and path to the STATUS_METHOD_NOT_ALLOWED [\#98](https://github.com/networknt/light-hybrid-4j/pull/98) ([stevehu](https://github.com/stevehu))
- fixes \#95 add keyResolver X509Certificate to the hybrid-security.yml [\#96](https://github.com/networknt/light-hybrid-4j/pull/96) ([stevehu](https://github.com/stevehu))


## [2.0.32](https://github.com/networknt/light-hybrid-4j/tree/2.0.32) (2021-10-19)


**Merged pull requests:**




## [2.0.31](https://github.com/networknt/light-hybrid-4j/tree/2.0.31) (2021-09-22)


**Merged pull requests:**


## [2.0.30](https://github.com/networknt/light-hybrid-4j/tree/2.0.30) (2021-08-23)


**Merged pull requests:**


## [2.0.29](https://github.com/networknt/light-hybrid-4j/tree/2.0.29) (2021-07-25)


**Merged pull requests:**




## [2.0.28](https://github.com/networknt/light-hybrid-4j/tree/2.0.28) (2021-06-27)


**Merged pull requests:**


## [2.0.27](https://github.com/networknt/light-hybrid-4j/tree/2.0.27) (2021-05-25)


**Merged pull requests:**


## [2.0.26](https://github.com/networknt/light-hybrid-4j/tree/2.0.26) (2021-04-27)


**Merged pull requests:**


## [2.0.25](https://github.com/networknt/light-hybrid-4j/tree/2.0.25) (2021-03-28)


**Merged pull requests:**




## [2.0.24](https://github.com/networknt/light-hybrid-4j/tree/2.0.24) (2021-02-24)


**Merged pull requests:**


- Bump jackson-databind from 2.10.4 to 2.10.5.1 [\#94](https://github.com/networknt/light-hybrid-4j/pull/94) ([dependabot](https://github.com/apps/dependabot))
## [2.0.23](https://github.com/networknt/light-hybrid-4j/tree/2.0.23) (2021-01-29)


**Merged pull requests:**


## [2.0.22](https://github.com/networknt/light-hybrid-4j/tree/2.0.22) (2020-12-22)


**Merged pull requests:**




## [2.0.21](https://github.com/networknt/light-hybrid-4j/tree/2.0.21) (2020-11-25)


**Merged pull requests:**


- fixes \#92 support cid uid for client_id and user_id for some jwt tokens [\#93](https://github.com/networknt/light-hybrid-4j/pull/93) ([stevehu](https://github.com/stevehu))
- fixes \#90 remove secret.yml from test config and update client and se… [\#91](https://github.com/networknt/light-hybrid-4j/pull/91) ([stevehu](https://github.com/stevehu))


## [2.0.20](https://github.com/networknt/light-hybrid-4j/tree/2.0.20) (2020-11-05)


**Merged pull requests:**


- fixes \#88 Adding support for scp claim in addition to scope claim for… [\#89](https://github.com/networknt/light-hybrid-4j/pull/89) ([stevehu](https://github.com/stevehu))
## [2.0.19](https://github.com/networknt/light-hybrid-4j/tree/2.0.19) (2020-11-01)


**Merged pull requests:**


- fixes \#86 get callerId from the header and put it into the auditInfo … [\#87](https://github.com/networknt/light-hybrid-4j/pull/87) ([stevehu](https://github.com/stevehu))
- Bump junit from 4.12 to 4.13.1 [\#85](https://github.com/networknt/light-hybrid-4j/pull/85) ([dependabot](https://github.com/apps/dependabot))
## [2.0.18](https://github.com/networknt/light-hybrid-4j/tree/2.0.18) (2020-10-01)


**Merged pull requests:**




## [2.0.17](https://github.com/networknt/light-hybrid-4j/tree/2.0.17) (2020-08-28)


**Merged pull requests:**


## [2.0.16](https://github.com/networknt/light-hybrid-4j/tree/2.0.16) (2020-08-01)


**Merged pull requests:**


## [2.0.15](https://github.com/networknt/light-hybrid-4j/tree/2.0.15) (2020-07-01)


**Merged pull requests:**


## [2.0.14](https://github.com/networknt/light-hybrid-4j/tree/2.0.14) (2020-05-29)


**Merged pull requests:**


## [2.0.13](https://github.com/networknt/light-hybrid-4j/tree/2.0.13) (2020-05-01)


**Merged pull requests:**


## [2.0.12](https://github.com/networknt/light-hybrid-4j/tree/2.0.12) (2020-03-31)


**Merged pull requests:**


## [2.0.11](https://github.com/networknt/light-hybrid-4j/tree/2.0.11) (2020-02-29)


**Merged pull requests:**


## [2.0.10](https://github.com/networknt/light-hybrid-4j/tree/2.0.10) (2020-01-31)


**Merged pull requests:**




## [2.0.9](https://github.com/networknt/light-hybrid-4j/tree/2.0.9) (2019-12-30)


**Merged pull requests:**


## [2.0.8](https://github.com/networknt/light-hybrid-4j/tree/2.0.8) (2019-11-27)


**Merged pull requests:**


## [2.0.7](https://github.com/networknt/light-hybrid-4j/tree/2.0.7) (2019-10-26)


**Merged pull requests:**


## [2.0.6](https://github.com/networknt/light-hybrid-4j/tree/2.0.6) (2019-09-13)


**Merged pull requests:**


## [2.0.5](https://github.com/networknt/light-hybrid-4j/tree/2.0.5) (2019-08-30)


**Merged pull requests:**




## [2.0.4](https://github.com/networknt/light-hybrid-4j/tree/2.0.4) (2019-08-16)


**Merged pull requests:**


## [2.0.3](https://github.com/networknt/light-hybrid-4j/tree/2.0.3) (2019-07-31)


**Merged pull requests:**




## [2.0.2](https://github.com/networknt/light-hybrid-4j/tree/2.0.2) (2019-07-10)


**Merged pull requests:**


## [2.0.1](https://github.com/networknt/light-hybrid-4j/tree/2.0.1) (2019-06-13)


**Merged pull requests:**


## [1.6.4](https://github.com/networknt/light-hybrid-4j/tree/1.6.4) (2019-06-10)


**Merged pull requests:**


## [1.6.2](https://github.com/networknt/light-hybrid-4j/tree/1.6.2) (2019-05-17)


**Merged pull requests:**


## [1.6.1](https://github.com/networknt/light-hybrid-4j/tree/1.6.1) (2019-05-03)


**Merged pull requests:**


## [1.6.0](https://github.com/networknt/light-hybrid-4j/tree/1.6.0) (2019-04-05)


**Merged pull requests:**


## [1.5.31](https://github.com/networknt/light-hybrid-4j/tree/1.5.31) (2019-03-02)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.30...1.5.31)

## [1.5.30](https://github.com/networknt/light-hybrid-4j/tree/1.5.30) (2019-02-21)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.29...1.5.30)

## [1.5.29](https://github.com/networknt/light-hybrid-4j/tree/1.5.29) (2019-02-16)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.28...1.5.29)

## [1.5.28](https://github.com/networknt/light-hybrid-4j/tree/1.5.28) (2019-01-13)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.27...1.5.28)

## [1.5.27](https://github.com/networknt/light-hybrid-4j/tree/1.5.27) (2019-01-12)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.25...1.5.27)

## [1.5.25](https://github.com/networknt/light-hybrid-4j/tree/1.5.25) (2018-12-24)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.24...1.5.25)

**Closed issues:**

- log validation error in the handler [\#46](https://github.com/networknt/light-hybrid-4j/issues/46)

## [1.5.24](https://github.com/networknt/light-hybrid-4j/tree/1.5.24) (2018-12-15)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.23...1.5.24)

**Closed issues:**

- add a new default method to getStatus from a Status object [\#45](https://github.com/networknt/light-hybrid-4j/issues/45)

## [1.5.23](https://github.com/networknt/light-hybrid-4j/tree/1.5.23) (2018-12-01)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.22...1.5.23)

## [1.5.22](https://github.com/networknt/light-hybrid-4j/tree/1.5.22) (2018-11-10)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.21...1.5.22)

## [1.5.21](https://github.com/networknt/light-hybrid-4j/tree/1.5.21) (2018-10-05)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.20...1.5.21)

## [1.5.20](https://github.com/networknt/light-hybrid-4j/tree/1.5.20) (2018-10-05)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.19...1.5.20)

**Closed issues:**

- remove security.yml from module jar file [\#44](https://github.com/networknt/light-hybrid-4j/issues/44)

## [1.5.19](https://github.com/networknt/light-hybrid-4j/tree/1.5.19) (2018-09-22)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.18...1.5.19)

**Closed issues:**

- clear output api path during server startup [\#42](https://github.com/networknt/light-hybrid-4j/issues/42)
- update the way error is handled in handler [\#41](https://github.com/networknt/light-hybrid-4j/issues/41)
- JsonHandler needs to check if hybrid-security.yml exists before falling back to security.yml [\#40](https://github.com/networknt/light-hybrid-4j/issues/40)
- switch to http-string module for HttpString headers constants [\#39](https://github.com/networknt/light-hybrid-4j/issues/39)
- add default method getStatus to Handler interface [\#37](https://github.com/networknt/light-hybrid-4j/issues/37)

## [1.5.18](https://github.com/networknt/light-hybrid-4j/tree/1.5.18) (2018-08-16)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.17...1.5.18)

**Closed issues:**

- remove dependencies on XLogger [\#36](https://github.com/networknt/light-hybrid-4j/issues/36)
- flatten the config files into the same directory for k8s [\#35](https://github.com/networknt/light-hybrid-4j/issues/35)
- support specific hybrid security configuration [\#33](https://github.com/networknt/light-hybrid-4j/issues/33)
- upgrade to undertow 2.0.11.Final [\#32](https://github.com/networknt/light-hybrid-4j/issues/32)

**Merged pull requests:**

- fixes \#33 support specific hybrid security configuration [\#34](https://github.com/networknt/light-hybrid-4j/pull/34) ([stevehu](https://github.com/stevehu))

## [1.5.17](https://github.com/networknt/light-hybrid-4j/tree/1.5.17) (2018-07-15)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.16...1.5.17)

## [1.5.16](https://github.com/networknt/light-hybrid-4j/tree/1.5.16) (2018-07-05)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.15...1.5.16)

## [1.5.15](https://github.com/networknt/light-hybrid-4j/tree/1.5.15) (2018-06-18)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.14...1.5.15)

**Closed issues:**

- switch to default setExchangeStatus method for errors [\#31](https://github.com/networknt/light-hybrid-4j/issues/31)

## [1.5.14](https://github.com/networknt/light-hybrid-4j/tree/1.5.14) (2018-05-19)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.13...1.5.14)

**Closed issues:**

- update VerifyJwt signature and security.yml [\#30](https://github.com/networknt/light-hybrid-4j/issues/30)
- Log error message on the server if validation error occurs [\#29](https://github.com/networknt/light-hybrid-4j/issues/29)

**Merged pull requests:**

- Resources handler POC [\#27](https://github.com/networknt/light-hybrid-4j/pull/27) ([NicholasAzar](https://github.com/NicholasAzar))

## [1.5.13](https://github.com/networknt/light-hybrid-4j/tree/1.5.13) (2018-04-20)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.12...1.5.13)

**Closed issues:**

- hybrid service path configurable  [\#28](https://github.com/networknt/light-hybrid-4j/issues/28)

## [1.5.12](https://github.com/networknt/light-hybrid-4j/tree/1.5.12) (2018-04-07)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.11...1.5.12)

## [1.5.11](https://github.com/networknt/light-hybrid-4j/tree/1.5.11) (2018-03-31)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.10...1.5.11)

**Closed issues:**

- need to pass the exchange to the hybrid handlers for headers and errors [\#25](https://github.com/networknt/light-hybrid-4j/issues/25)
- add more debug info into the schema merger and validation [\#23](https://github.com/networknt/light-hybrid-4j/issues/23)
- The json handler should support get method as well. [\#14](https://github.com/networknt/light-hybrid-4j/issues/14)

**Merged pull requests:**

- Feature/refactor exchange responses [\#26](https://github.com/networknt/light-hybrid-4j/pull/26) ([NicholasAzar](https://github.com/NicholasAzar))
- feat\(zip\): Adding handler to return a zip object to the client. [\#24](https://github.com/networknt/light-hybrid-4j/pull/24) ([NicholasAzar](https://github.com/NicholasAzar))

## [1.5.10](https://github.com/networknt/light-hybrid-4j/tree/1.5.10) (2018-03-02)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.9...1.5.10)

**Closed issues:**

- add subject\_claims and access\_claims into auditInfo attachment [\#22](https://github.com/networknt/light-hybrid-4j/issues/22)

## [1.5.9](https://github.com/networknt/light-hybrid-4j/tree/1.5.9) (2018-02-21)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.8...1.5.9)

**Closed issues:**

- update travis CI to only build from master branch [\#21](https://github.com/networknt/light-hybrid-4j/issues/21)
- update JsonSchemaFactory instance creation [\#20](https://github.com/networknt/light-hybrid-4j/issues/20)

## [1.5.8](https://github.com/networknt/light-hybrid-4j/tree/1.5.8) (2018-02-03)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.7...1.5.8)

## [1.5.7](https://github.com/networknt/light-hybrid-4j/tree/1.5.7) (2018-01-09)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.6...1.5.7)

## [1.5.6](https://github.com/networknt/light-hybrid-4j/tree/1.5.6) (2017-12-28)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.4...1.5.6)

**Closed issues:**

- Update default security.yml in rpc-security [\#19](https://github.com/networknt/light-hybrid-4j/issues/19)
- Maven build warnings [\#18](https://github.com/networknt/light-hybrid-4j/issues/18)

## [1.5.4](https://github.com/networknt/light-hybrid-4j/tree/1.5.4) (2017-11-21)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.3...1.5.4)

## [1.5.3](https://github.com/networknt/light-hybrid-4j/tree/1.5.3) (2017-11-20)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.2...1.5.3)

## [1.5.2](https://github.com/networknt/light-hybrid-4j/tree/1.5.2) (2017-11-20)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.1...1.5.2)

## [1.5.1](https://github.com/networknt/light-hybrid-4j/tree/1.5.1) (2017-11-09)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.5.0...1.5.1)

## [1.5.0](https://github.com/networknt/light-hybrid-4j/tree/1.5.0) (2017-10-21)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.4.6...1.5.0)

**Closed issues:**

- Upgrade dependencies and add maven-version [\#17](https://github.com/networknt/light-hybrid-4j/issues/17)
- Move payload into a sub attribute data in the request body [\#16](https://github.com/networknt/light-hybrid-4j/issues/16)

## [1.4.6](https://github.com/networknt/light-hybrid-4j/tree/1.4.6) (2017-09-24)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.4.4...1.4.6)

## [1.4.4](https://github.com/networknt/light-hybrid-4j/tree/1.4.4) (2017-09-21)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.4.3...1.4.4)

## [1.4.3](https://github.com/networknt/light-hybrid-4j/tree/1.4.3) (2017-09-10)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.4.2...1.4.3)

## [1.4.2](https://github.com/networknt/light-hybrid-4j/tree/1.4.2) (2017-08-31)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.4.1...1.4.2)

## [1.4.1](https://github.com/networknt/light-hybrid-4j/tree/1.4.1) (2017-08-30)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.4.0...1.4.1)

**Closed issues:**

- Upgrade to newer version of Undertow and Jackson [\#15](https://github.com/networknt/light-hybrid-4j/issues/15)

## [1.4.0](https://github.com/networknt/light-hybrid-4j/tree/1.4.0) (2017-08-22)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.3.5...1.4.0)

**Closed issues:**

- Replace Client with Http2Client and remove dependency of apache httpclient [\#13](https://github.com/networknt/light-hybrid-4j/issues/13)
- Upgrade to Undertow 1.4.18.Final and remove JsonPath from pom.xml [\#12](https://github.com/networknt/light-hybrid-4j/issues/12)

## [1.3.5](https://github.com/networknt/light-hybrid-4j/tree/1.3.5) (2017-08-01)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.3.4...1.3.5)

**Merged pull requests:**

- Multipart handler support [\#11](https://github.com/networknt/light-hybrid-4j/pull/11) ([NicholasAzar](https://github.com/NicholasAzar))

## [1.3.4](https://github.com/networknt/light-hybrid-4j/tree/1.3.4) (2017-07-08)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.3.3...1.3.4)

## [1.3.3](https://github.com/networknt/light-hybrid-4j/tree/1.3.3) (2017-06-14)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.3.2...1.3.3)

## [1.3.2](https://github.com/networknt/light-hybrid-4j/tree/1.3.2) (2017-06-14)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.3.1...1.3.2)

**Closed issues:**

- Update security handler to populate AuditInfo exchange attachment for Audit and Metrics [\#10](https://github.com/networknt/light-hybrid-4j/issues/10)
- rpc-security should populate auditInfo like rest in order to enable metrics [\#9](https://github.com/networknt/light-hybrid-4j/issues/9)
- when multiple jars deployed on one hybrid server, the schemas in these jars need to be merged in order to do validation and jwt scope verification [\#8](https://github.com/networknt/light-hybrid-4j/issues/8)

## [1.3.1](https://github.com/networknt/light-hybrid-4j/tree/1.3.1) (2017-06-03)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.3.0...1.3.1)

**Closed issues:**

- Add JwtVerifyHandler for signature and expiration verification [\#7](https://github.com/networknt/light-hybrid-4j/issues/7)
- Null pointer exception when navigating to localhost:8080/api/json in browser [\#6](https://github.com/networknt/light-hybrid-4j/issues/6)

## [1.3.0](https://github.com/networknt/light-hybrid-4j/tree/1.3.0) (2017-05-06)
[Full Changelog](https://github.com/networknt/light-hybrid-4j/compare/1.2.8...1.3.0)

**Closed issues:**

- change project name to light-hybrid-4j from light-java-hybrid as java is a trademark of Oracle [\#5](https://github.com/networknt/light-hybrid-4j/issues/5)

## [1.2.8](https://github.com/networknt/light-hybrid-4j/tree/1.2.8) (2017-05-02)
**Closed issues:**

- Bypass JWT verification if enableVerifyJwt is false in security.yml [\#4](https://github.com/networknt/light-hybrid-4j/issues/4)
- Add jwt token verification for security  [\#3](https://github.com/networknt/light-hybrid-4j/issues/3)
- Add json schema validator for json rpc in hybrid [\#2](https://github.com/networknt/light-hybrid-4j/issues/2)
- Add Colfer support for RPC along with JSON [\#1](https://github.com/networknt/light-hybrid-4j/issues/1)



\* *This Change Log was automatically generated by [github_changelog_generator](https://github.com/skywinder/Github-Changelog-Generator)*
