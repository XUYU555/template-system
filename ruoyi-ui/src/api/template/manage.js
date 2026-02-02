import request from "@/utils/request";

// 查询算法模板
export function getListTemplate(params) {
  return request({
    url: "/template/list/",
    method: "get",
    params: params,
  });
}

export function getAlgorthmCateGory(categoryId) {
  return request({
    url: "/template/category/" + categoryId,
    method: "get",
  });
}

export function deleteAlgorthmTemplate(templateIds) {
  return request({
    url: "/template/delete",
    method: "delete",
    data: templateIds,
  });
}
