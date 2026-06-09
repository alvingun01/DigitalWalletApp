angular.module("walletApp").controller("transferController", ["$scope", "$location", "httpService", function ($scope, $location, httpService) {

    $scope.coins = [];
    $scope.transfer_to = "";
    $scope.amount = "";
    $scope.coinSelection = [];
    $scope.coinSelected = "";

    httpService.getTokensOfUser().then(function (response) {
        $scope.coins = response.data;
        $scope.coinSelection = $scope.coins.assets;
    }).catch(function (error) {
        console.log(error);
        $location.path("/login");
    });

    $scope.back = function () {
        $location.path("/portfolio");
    }

    $scope.transfer = function () {
        httpService.transfer({
            recipient: $scope.transfer_to,
            tokenSymbol: $scope.coinSelected,
            amount: $scope.amount
        }).then(function (response) {
            alert("Transfer successful");
            $location.path("/portfolio");
        }).catch(function (error) {
            console.log(error);

            var msg = "Transfer failed";
            if (error && error.data) {
                if (typeof error.data === "string") {
                    msg = error.data;
                } else if (error.data.error) {
                    msg = error.data.error;
                } else if (error.data.message) {
                    msg = error.data.message;
                } else {
                    msg = Object.values(error.data).join(", ");
                }
            }
            alert(msg);
        });
    };
}]);
