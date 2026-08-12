<!-- .slide: data-background-color="#6db33f" -->
# Modern Enterprise Java
### Spring Boot 4.1 & Spring AI 2.0
DaShaun Carter | Spring Developer Advocate

[DaShaun.com](https://dashaun.com)

Notes:
Welcome. This is for Java developers: no AI background required. Down is personal/context; right begins the technical story. (1:00)

---

## DaShaun Carter

- <span id="the-number-of-days">…</span> days as Spring Developer Advocate, VMware Tanzu
    - 411 days as Sr. Partner Solution Architect, Redis <!-- .element: class="fragment" -->
    - 845 days as Sr. Platform Architect, Pivotal/VMware <!-- .element: class="fragment" -->
    - 985 days as VP of Engineering, Mobile Capital Group/MedZero <!-- .element: class="fragment" -->
    - 1,995 days as Tech Lead Engineer, Garmin Connect <!-- .element: class="fragment" -->

Notes:
Good morning, I'm DaShaun Carter. I am a Spring Developer Advocate at VMware Tanzu, and this number updates itself from December 20, 2021. Reveal the earlier roles one at a time: Redis, Pivotal and VMware, MedZero, and Garmin Connect. I've done some things; today we are going to use that experience to connect enterprise Java foundations with production AI. (0:50)

[Sources]
- https://dashaun.com/intro/#/0/0/3
- https://github.com/dashaun/intro/blob/main/docs/markdown/0-intro.md
- https://github.com/dashaun/intro/blob/main/docs/index.html

---

![Spring Office Hours](images/spring-office-hours-blank.png)

### [SpringOfficeHours.io](https://springofficehours.io)

Notes:
Spring Office Hours is where the conversation continues—bring the questions that do not fit into fifty minutes. (0:20)

[Sources]
- https://dashaun.com/engineering-autonomous-agents-embabel-spring/#/0/2

---

![AAIF Ambassador 2026](images/aaif-ambassador-2026.png)

Notes:
I am also an Agentic AI Foundation Ambassador for 2026. That work keeps me close to the open standards and communities shaping agentic systems. (0:15)

[Sources]
- https://dashaun.com/intro/#/0/2
- https://github.com/dashaun/intro/blob/main/docs/images/aaif-ambassador-2026.png

---

<a href="https://link.springer.com/book/9798868826399">
  <img src="images/book_cover.jpg" alt="Pro Spring Boot 4" style="max-height: 600px;">
</a>

Notes:
This is my new book, Pro Spring Boot 4. It is the practical companion for going deeper after this high-level session; the cover links directly to it. (0:20)

[Sources]
- https://link.springer.com/book/9798868826399
- https://dashaun.com/engineering-autonomous-agents-embabel-spring/#/0/3

---

![CoffeeSoftware](images/coffeesoftware_banner.jpg)

#### [youtube.com/@coffeesoftware](https://youtube.com/@coffeesoftware)

Notes:
CoffeeSoftware is where I build and discuss software in public. Subscribe if you want more practical Spring, Java, and AI work after this session. (0:15)

[Sources]
- https://dashaun.com/intro/#/0/4
- https://github.com/dashaun/intro/blob/main/docs/images/coffeesoftware_banner.jpg

---

## Now We Are Connected
### [DaShaun.com](https://dashaun.com)
Slides, code, events, and every social link live there.

Notes:
Keep this durable landing page identical to the reference introduction. (0:20)

---

![Family Dinner](images/family.jpg)

Notes:
When you come to my house for dinner, if you leave hungry, that's your fault. Use this as the human close to the personal introduction, then move into the technical story. (0:20)

[Sources]
- https://dashaun.com/engineering-autonomous-agents-embabel-spring/#/0/4

---

## Enterprise Java Has Two New Jobs

<p class="big">Move data safely.<br>Move decisions safely.</p>

Notes:
Boot provides the operational foundation. Spring AI adds model-mediated decisions without abandoning Spring engineering practices. (0:50)

---

## One Repository. One Incident.

<p class="flow">HTTP / gRPC → incident assistant → JPA<br>↙ signals &nbsp;&nbsp; ↓ model &nbsp;&nbsp; ↘ MCP runbook<br>one distributed trace → Grafana</p>

Notes:
Preview the sample. Right arrow now moves to Boot 4.1. (0:30)
