console.log("userJoin.js in");


let emailCheckOk = false;


// 중복 확인 버튼
document.getElementById("emailCheck")
    .addEventListener("click",()=>{

        const email =
            document.getElementById("e").value.trim();


        if(email === ""){
            alert("email 입력하세요");
            return;
        }


        fetch(`/user/checkEmail?email=${email}`)
            .then(response => response.text())
            .then(result=>{

                const msg =
                    document.getElementById("emailMsg");


                if(result === "1"){

                    emailCheckOk = false;

                    msg.innerHTML =
                        "<span class='text-danger'>이미 존재하는 이메일입니다.</span>";

                }else{

                    emailCheckOk = true;

                    msg.innerHTML =
                        "<span class='text-success'>사용 가능한 이메일입니다.</span>";

                }

            });

    });



// 회원가입 버튼 체크
document.querySelector("form")
    .addEventListener("submit",(e)=>{


        const email =
            document.getElementById("e").value.trim();


        if(email === ""){

            alert("email 입력하세요");
            e.preventDefault();
            return;

        }


        if(!emailCheckOk){

            alert("이메일 중복 확인을 해주세요.");
            e.preventDefault();
            return;

        }


    });